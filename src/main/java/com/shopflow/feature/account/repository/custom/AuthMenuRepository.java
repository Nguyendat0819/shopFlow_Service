package com.shopflow.feature.account.repository.custom;

import com.shopflow.common.persistence.BaseRepository;
import com.shopflow.feature.account.entity.AuthMenu;
import org.springframework.stereotype.Repository;

// Chuẩn bị truy vấn danh mục menu và cây điều hướng theo role.
@Repository
public interface AuthMenuRepository extends BaseRepository<AuthMenu, Long> {

    // TODO [Bước 3.8]: Thêm tìm kiếm phân trang menu theo code/name/status và truy vấn toàn bộ menu active theo sort_order.
    // Page<AuthMenu> searchActive(String keyword, MenuStatus status, Pageable pageable);
    // List<AuthMenu> findActiveMenusInDisplayOrder();

    // TODO [Bước 3.9]: Thêm kiểm tra menu cha, menu con và role-menu trước khi sửa/xóa menu.
    // Optional<AuthMenu> findActiveByCode(String menuCode);
    // boolean hasChildren(String menuCode);
    // boolean isAssignedToAnyRole(String menuCode);
}
