package com.shopflow.feature.account.service.impl;

import com.shopflow.common.exception.BusinessException;
import com.shopflow.common.response.DomainCode;
import com.shopflow.common.response.PageResponse;
import com.shopflow.feature.account.constant.AccountConst;
import com.shopflow.feature.account.constant.RoleErrorCode;
import com.shopflow.feature.account.entity.AuthRole;
import com.shopflow.feature.account.mapper.RoleMapper;
import com.shopflow.feature.account.model.request.RoleCreateRequest;
import com.shopflow.feature.account.model.request.RoleSearchRequest;
import com.shopflow.feature.account.model.request.RoleUpdateRequest;
import com.shopflow.feature.account.model.response.RoleDetailResponse;
import com.shopflow.feature.account.model.response.RoleResponse;
import com.shopflow.feature.account.repository.custom.AuthRoleRepository;
import com.shopflow.feature.account.repository.custom.RoleSearchRepository;
import com.shopflow.feature.account.service.AccountSuport;
import com.shopflow.feature.account.service.RoleManagementService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Chuẩn bị điều phối nghiệp vụ role; permission được lưu theo role-permission, menu phục vụ điều hướng.
@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleManagementServiceImpl implements RoleManagementService {
    private static final String ROLE_SEARCH_STARTED_LOG =
            "Bắt đầu tìm kiếm role: page={}, size={}, có lọc mã={}, có lọc tên={}";
    private static final String ROLE_SEARCH_COMPLETED_LOG =
            "Tìm kiếm role hoàn tất: page={}, số kết quả={}, tổng số role={}";
    private static final String ROLE_DETAIL_STARTED_LOG = "Bắt đầu lấy chi tiết role: code={}";
    private static final String ROLE_DETAIL_COMPLETED_LOG = "Lấy chi tiết role thành công: code={}";

    AuthRoleRepository roleRepository;
    RoleSearchRepository roleSearchRepository;
    RoleMapper roleMapper;

    // Tạo role sau khi kiểm tra tên và mã chưa được role đang hoạt động sử dụng.
    @Override
    public RoleResponse createRole(RoleCreateRequest request) {
        // Bước 1: Bảo đảm request tồn tại và chuẩn hóa tên role để lưu thống nhất.
        AccountSuport.requireNonNull(request);
        log.debug("Bắt đầu xử lý yêu cầu tạo role");
        String roleName = AccountSuport.requireLowercase(request.roleName());

        // Bước 2: Không cho phép hai role đang hoạt động có cùng tên hiển thị.
        if(roleRepository.existsByRoleNameAndIsDeleted(roleName,AccountConst.NOT_DELETED)){
            throw new BusinessException(RoleErrorCode.ROLE_NAME_ALREADY_EXISTS, roleName);
        }

        // Bước 3: Không cho phép dùng lại mã role đang thuộc một role chưa xóa mềm.
        if (roleRepository.existsByCodeAndIsDeleted(request.code(), AccountConst.NOT_DELETED)){
            throw new BusinessException(RoleErrorCode.ROLE_CODE_ALREADY_EXISTS,request.code());
        }

        // Bước 4: Tạo entity từ dữ liệu request đã kiểm tra để chuyển sang persistence.
        AuthRole role = new AuthRole();
        role.setCode(request.code());
        role.setRoleName(roleName);
        role.setDescription(request.description());

        // Bước 5: Lưu role mới và ghi nhận sự kiện tạo role vào log.
        AuthRole savedRole = roleRepository.save(role);
        log.info("Tạo role thành công: code={}", savedRole.getCode());

        // Bước 6: Trả DTO công khai, không trả entity JPA trực tiếp qua API.
        return roleMapper.toRoleResponse(savedRole);
    }

    // Tìm role theo request, ánh xạ entity sang DTO và giữ metadata phân trang.
    @Override
    public PageResponse<RoleResponse> searchRoles(RoleSearchRequest request) {
        // Bước 1: Chặn request rỗng trước khi đọc các bộ lọc và thông tin trang.
        AccountSuport.requireNonNull(request);
        log.debug(ROLE_SEARCH_STARTED_LOG,
                request.getPage(),
                request.getSize(),
                request.getCode() != null && !request.getCode().isBlank(),
                request.getRoleName() != null && !request.getRoleName().isBlank());

        // Bước 2: Repository áp dụng điều kiện lọc và truy vấn một trang entity.
        Page<AuthRole> roles = roleSearchRepository.searchRoles(request);
        log.debug(ROLE_SEARCH_COMPLETED_LOG,
                roles.getNumber(),
                roles.getNumberOfElements(),
                roles.getTotalElements());

        // Bước 3: Page.map đổi từng entity sang DTO mà vẫn giữ thông tin phân trang.
        return PageResponse.of(roles.map(roleMapper::toRoleResponse));
    }

    // Lấy role chưa xóa theo mã, trả RL-001 nếu không tồn tại và ánh xạ sang DTO cơ bản.
    @Override
    public RoleDetailResponse getDetailRole(String code) {
        // Bước 1: Kiểm tra mã đầu vào và ghi nhận yêu cầu đọc chi tiết role.
        AccountSuport.requireNonNull(code);
        log.debug(ROLE_DETAIL_STARTED_LOG, code);

        // Bước 2: Chỉ tìm role chưa xóa; mã không tồn tại được trả về bằng mã lỗi riêng của Role.
        AuthRole role = roleRepository.findByCodeAndIsDeleted(code, AccountConst.NOT_DELETED)
                .orElseThrow(() -> new BusinessException(RoleErrorCode.ROLE_NOT_FOUND, code));

        // Bước 3: Chuyển entity sang response công khai và ghi nhận kết quả truy vấn thành công.
        RoleDetailResponse response = roleMapper.toRoleDetailResponse(role);
        log.debug(ROLE_DETAIL_COMPLETED_LOG, role.getCode());
        return response;
    }

    // Cập nhật tên và mô tả của role đang hoạt động, sau đó trả dữ liệu mới nhất.
    @Override
    public RoleResponse updateRole(String roleCode, RoleUpdateRequest request) {
        // Bước 1: Kiểm tra mã role và request trước khi truy vấn dữ liệu.
        String code = AccountSuport.requireText(roleCode);
        AccountSuport.requireNonNull(request);
        log.debug("Bắt đầu cập nhật role: code={}", code);

        // Bước 2: Chỉ cập nhật role chưa bị xóa mềm.
        AuthRole role = roleRepository.findByCodeAndIsDeleted(code, AccountConst.NOT_DELETED)
                .orElseThrow(() -> new BusinessException(RoleErrorCode.ROLE_NOT_FOUND, code));

        // Bước 3: Lưu các trường được phép thay đổi và ghi nhận sự kiện nghiệp vụ.
        role.setRoleName(request.roleName());
        role.setDescription(request.description());
        AuthRole savedRole = roleRepository.save(role);
        log.info("Cập nhật role thành công: code={}", savedRole.getCode());

        // Bước 4: Trả DTO thay vì để entity persistence thoát khỏi service.
        return roleMapper.toRoleResponse(savedRole);
    }

    // Xóa mềm role đang hoạt động và trả thông tin role sau khi xóa.
    @Override
    @Transactional
    public RoleResponse deleteRole(String roleCode) {
        // Bước 1: Kiểm tra mã role trước khi tìm dữ liệu cần xóa.
        String code = AccountSuport.requireText(roleCode);
        log.debug("Bắt đầu xóa mềm role: code={}", code);

        // Bước 2: Chỉ cho phép xóa role hiện vẫn đang hoạt động.
        AuthRole role = roleRepository.findByCodeAndIsDeleted(code, AccountConst.NOT_DELETED)
                .orElseThrow(() -> new BusinessException(RoleErrorCode.ROLE_NOT_FOUND, code));

        // Bước 3: Đánh dấu xóa mềm để không phá liên kết lịch sử tới role.
        role.setIsDeleted(AccountConst.DELETED);
        AuthRole deletedRole = roleRepository.save(role);

        // Bước 4: Ghi nhận kết quả xóa và trả DTO cho API.
        log.info("Xóa mềm role thành công: code={}", deletedRole.getCode());
        return roleMapper.toRoleResponse(deletedRole);
    }

    // TODO [Bước 4.5]: Bổ sung repository role-permission, role-menu, account-role và audit qua constructor.

    // private final RolePermissionRepository rolePermissionRepository;
    // private final RoleMenuRepository roleMenuRepository;
    // private final AccountRoleRepository accountRoleRepository;
    // private final RoleAuditRepository roleAuditRepository;
    // TODO [Bước 4.6]: Với danh sách code, kiểm tra toàn bộ bản ghi tồn tại theo lô trước khi thay liên kết.
    // @Transactional
    // public RoleDetailResponse replaceRolePermissions(String roleCode, RolePermissionsRequest request) { ... }
    // TODO [Bước 4.7]: Khi gán role cho account, người thao tác phải có mọi permission của role đó.
    // @Transactional
    // public AccountRolesResponse replaceAccountRoles(String userCode, RoleAssignmentRequest request) { ... }
    // TODO [Bước 4.8]: Không cho tự gỡ admin:role:assign và luôn giữ ít nhất một account ACTIVE có quyền này.
    // TODO [Bước 4.9]: Khi role xóa mềm, giữ nguyên liên kết; trả số account ảnh hưởng và yêu cầu xác nhận.
    // @Transactional
    // public RoleResponse updateRoleStatus(String roleCode, RoleStatusRequest request) { ... }
    // TODO [Bước 4.10]: Ghi audit và làm mới quyền hiệu lực của account bị ảnh hưởng ngay sau thay đổi.
}
