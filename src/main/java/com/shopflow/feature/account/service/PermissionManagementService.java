package com.shopflow.feature.account.service;

// Chuẩn bị nghiệp vụ riêng cho danh mục permission; việc gán permission vào role thuộc RoleManagementService.
public interface PermissionManagementService {

    // TODO [Bước 4.11]: Thêm tìm kiếm phân trang permission theo code và tên.
    // PageResponse<PermissionResponse> searchPermissions(PermissionSearchRequest request);

    // TODO [Bước 4.12]: Thêm tạo/cập nhật/xóa permission; từ chối xóa khi còn role sử dụng.
    // PermissionResponse createPermission(PermissionCreateRequest request);
    // PermissionResponse updatePermission(String permissionCode, PermissionUpdateRequest request);
    // void deletePermission(String permissionCode);
}
