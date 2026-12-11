package com.shopflow.feature.account.controller.api;

// Chuẩn bị hợp đồng REST riêng cho danh mục permission.
public interface PermissionAdminApi {

    // TODO [Bước 2.5]: Khai báo GET phân trang /api/admin/permissions với ADMIN_ROLE_SEARCH.
    // ApiResponse<PageResponse<PermissionResponse>> searchPermissions(@Valid PermissionSearchRequest request);

    // TODO [Bước 2.6]: Khai báo POST/PUT/DELETE permission với ADMIN_ROLE_MANAGE.
    // ApiResponse<PermissionResponse> createPermission(@Valid @RequestBody PermissionCreateRequest request);
    // ApiResponse<PermissionResponse> updatePermission(String permissionCode, @Valid PermissionUpdateRequest request);
    // ApiResponse<Void> deletePermission(String permissionCode);

    // TODO [Bước 2.7]: Không nhận code khi cập nhật; từ chối xóa permission còn được bất kỳ role nào sử dụng.
}
