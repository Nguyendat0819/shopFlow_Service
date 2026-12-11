package com.shopflow.feature.account.repository.custom;

// Chuẩn bị truy vấn cho danh sách menu điều hướng được gán trực tiếp cho role.
public interface RoleMenuRepository {

    // TODO [Bước 3.13]: Lấy menu code của role và menu hiện hành của account theo các role active.
    // List<String> findMenuCodes(String roleCode);
    // List<MenuTreeDto> findVisibleMenus(String userCode);

    // TODO [Bước 3.14]: Thay toàn bộ menu của role trong transaction; khóa ghép chặn liên kết trùng.
    // void replaceRoleMenus(String roleCode, Collection<String> menuCodes);
}
