package com.shopflow.feature.account.controller.api;

// Chuẩn bị hợp đồng REST riêng cho danh mục menu và menu của người dùng hiện tại.
public interface MenuAdminApi {

    // TODO [Bước 2.8]: Khai báo GET phân trang /api/admin/menus với ADMIN_ROLE_SEARCH.
    // ApiResponse<PageResponse<MenuResponse>> searchMenus(@Valid MenuSearchRequest request);

    // TODO [Bước 2.9]: Khai báo POST/PUT/PATCH/DELETE menu với ADMIN_ROLE_MANAGE; code bất biến sau khi tạo.
    // ApiResponse<MenuResponse> createMenu(@Valid @RequestBody MenuCreateRequest request);
    // ApiResponse<MenuResponse> updateMenu(String menuCode, @Valid MenuUpdateRequest request);
    // ApiResponse<MenuResponse> updateMenuStatus(String menuCode, @Valid MenuStatusRequest request);

    // TODO [Bước 2.10]: Khai báo GET /api/me/menus; chỉ trả menu được gán qua role active và có tổ tiên ACTIVE.
    // ApiResponse<List<MenuTreeResponse>> getCurrentUserMenus();
}
