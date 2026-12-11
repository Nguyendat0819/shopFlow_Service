package com.shopflow.feature.account.controller.api;

import com.shopflow.common.response.ApiResponse;
import com.shopflow.common.response.PageResponse;
import com.shopflow.common.security.RequiresPermission;
import com.shopflow.feature.account.constant.AccountConst;
import com.shopflow.feature.account.model.request.RoleCreateRequest;
import com.shopflow.feature.account.model.request.RoleSearchRequest;
import com.shopflow.feature.account.model.request.RoleUpdateRequest;
import com.shopflow.feature.account.model.response.RoleDetailResponse;
import com.shopflow.feature.account.model.response.RoleResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import static com.shopflow.feature.account.constant.PermissionDefine.ADMIN_ROLE_MANAGE;
import static com.shopflow.feature.account.constant.PermissionDefine.ADMIN_ROLE_SEARCH;

// Chuẩn bị hợp đồng REST riêng cho quản trị role và các liên kết thuộc role.
@RequestMapping(AccountConst.ROLE_API_BASE_PATH)
public interface RoleAdminApi {

    // TODO [Bước 2.1]: Khai báo GET/POST/PUT/PATCH cho /api/admin/roles.
    // GET dự kiến dùng ADMIN_ROLE_SEARCH; hiện annotation kiểm tra quyền bên dưới vẫn đang tắt.
    // Spring bind query parameters vào request rồi kiểm tra ràng buộc trước khi chuyển tới controller.
     @GetMapping
    // @RequiresPermission(ADMIN_ROLE_SEARCH)
     ApiResponse<PageResponse<RoleResponse>> searchRoles(@Valid RoleSearchRequest request);

    // Lấy thông tin cơ bản của role theo mã; quyền đọc chỉ được áp dụng khi bật annotation này.
    @GetMapping("/{code}")
    // @RequiresPermission(ADMIN_ROLE_SEARCH)
    ApiResponse<RoleDetailResponse> getDetailRole(@PathVariable("code") String code);

     @PostMapping
//     @RequiresPermission(ADMIN_ROLE_MANAGE)
     ApiResponse<RoleResponse> createRole(@Valid @RequestBody RoleCreateRequest request);

    // Cập nhật thông tin role khi người gọi có quyền quản lý role.
    @PutMapping("/{code}")
//    @RequiresPermission(ADMIN_ROLE_MANAGE)
    ApiResponse<RoleResponse> updateRole(@PathVariable("code") String code, @Valid @RequestBody RoleUpdateRequest request
    );

    // Xóa mềm role khi người gọi có quyền quản lý role.
    @DeleteMapping("/{code}")
//    @RequiresPermission(ADMIN_ROLE_MANAGE)
    ApiResponse<RoleResponse> deleteRole(@PathVariable("code") String code);
    // TODO [Bước 2.2]: Khai báo xem số tài khoản bị ảnh hưởng và xác nhận vô hiệu hóa/khôi phục role.
    // ApiResponse<RoleImpactResponse> getRoleDeactivationImpact(String roleCode);
    // ApiResponse<RoleResponse> updateRoleStatus(String roleCode, @Valid RoleStatusRequest request);

    // TODO [Bước 2.3]: Chi tiết role phải trả danh sách permission và menu được gán; permission gắn trực tiếp với role.
    // ApiResponse<RoleDetailResponse> replaceRolePermissions(String roleCode, @Valid RolePermissionsRequest request);
    // ApiResponse<RoleDetailResponse> replaceRoleMenus(String roleCode, @Valid RoleMenusRequest request);

    // TODO [Bước 2.4]: Khai báo GET/PUT /api/admin/accounts/{userCode}/roles với ADMIN_ROLE_ASSIGN.
    // ApiResponse<AccountRolesResponse> replaceAccountRoles(String userCode, @Valid RoleAssignmentRequest request);
}
