package com.shopflow.feature.account.service;

// Chuẩn bị nghiệp vụ riêng cho menu điều hướng; menu không thay thế kiểm tra permission của API.
public interface MenuManagementService {

    // TODO [Bước 4.13]: Thêm tìm kiếm phân trang và tạo/cập nhật/xóa mềm menu.
    // PageResponse<MenuResponse> searchMenus(MenuSearchRequest request);
    // MenuResponse createMenu(MenuCreateRequest request);
    // MenuResponse updateMenu(String menuCode, MenuUpdateRequest request);
    // MenuResponse updateMenuStatus(String menuCode, MenuStatusRequest request);

    // TODO [Bước 4.14]: Dựng cây menu theo role active; ẩn nhánh có tổ tiên không ACTIVE.
    // List<MenuTreeResponse> getCurrentUserMenus(String userCode);
}
