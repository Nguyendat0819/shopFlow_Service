package com.shopflow.feature.account.repository.custom;

// Chuẩn bị truy vấn cho quan hệ role-permission; danh sách quyền hiệu lực là hợp quyền của các role active.
public interface RolePermissionRepository {

    // TODO [Bước 3.10]: Lấy permission code của một role và hợp quyền của các role active theo user_code.
    // List<String> findPermissionCodes(String roleCode);
    // Set<String> findEffectivePermissionCodes(String userCode);
    // @Query(value = "SELECT DISTINCT rp.permission_code FROM ShopFlow.auth_user_role ur ...", nativeQuery = true)
    // List<String> findEffectivePermissionsByUserCode(@Param("userCode") String userCode);

    // TODO [Bước 3.11]: Thay toàn bộ permission của role trong transaction; khóa ghép chặn liên kết trùng.
    // void replaceRolePermissions(String roleCode, Collection<String> permissionCodes);

    // TODO [Bước 3.12]: Đếm account ACTIVE còn quyền admin:role:assign sau thay đổi để bảo vệ admin cuối cùng.
    // long countActiveAccountsWithPermission(String permissionCode, String excludedUserCode, String excludedRoleCode);
}
