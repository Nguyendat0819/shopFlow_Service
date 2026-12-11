package com.shopflow.feature.account.service;

import com.shopflow.common.response.PageResponse;
import com.shopflow.feature.account.model.request.RoleCreateRequest;
import com.shopflow.feature.account.model.request.RoleSearchRequest;
import com.shopflow.feature.account.model.request.RoleUpdateRequest;
import com.shopflow.feature.account.model.response.RoleDetailResponse;
import com.shopflow.feature.account.model.response.RoleResponse;

// Chuẩn bị nghiệp vụ quản lý role và các permission/menu được gán cho role.
public interface RoleManagementService {

    // TODO [Bước 4.1]: Thêm tạo, sửa, tìm kiếm và đổi trạng thái role.
     RoleResponse createRole(RoleCreateRequest request);
    // Tìm role theo bộ lọc và thông tin phân trang rồi trả kết quả cho controller.
     PageResponse<RoleResponse> searchRoles(RoleSearchRequest request);
    // Tìm role đang hoạt động theo mã và trả dữ liệu chi tiết cơ bản cho controller.
    RoleDetailResponse getDetailRole(String code);
    // Cập nhật tên và mô tả của role theo mã role.
    RoleResponse updateRole(String roleCode, RoleUpdateRequest request);
    // Xóa mềm role theo mã để giữ nguyên các liên kết lịch sử.
    RoleResponse deleteRole(String roleCode);
    // RoleImpactResponse getRoleDeactivationImpact(String roleCode);
    // RoleResponse updateRoleStatus(String roleCode, RoleStatusRequest request);

    // TODO [Bước 4.2]: Lấy chi tiết role kèm danh sách permission và menu hiện được gán.
    // RoleDetailResponse getRoleDetails(String roleCode);

    // TODO [Bước 4.3]: Thay permission/menu của role và role được gán cho account theo danh sách code.
    // RoleDetailResponse replaceRolePermissions(String roleCode, RolePermissionsRequest request);
    // RoleDetailResponse replaceRoleMenus(String roleCode, RoleMenusRequest request);
    // AccountRolesResponse replaceAccountRoles(String userCode, RoleAssignmentRequest request);

    // TODO [Bước 4.4]: Chặn leo thang quyền, bảo vệ admin cuối, ghi audit và làm mới cache trong transaction.
}
