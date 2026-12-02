package com.shopflow.feature.account.constant;

// Mã quyền của module Account theo quy ước module:resource:action (D-01, BR-RBAC-14).
public final class PermissionDefine {

    // Ngăn tạo đối tượng từ lớp chỉ chứa hằng số.
    private PermissionDefine() {
    }

    // Quản trị tài khoản (FR-ACC-09, FR-ACC-10).
    // GET /api/admin/accounts (dự kiến) — ADMIN, menu ADMIN_ACCOUNT
    public static final String ADMIN_ACCOUNT_READ = "admin:account:read";

    // GET /api/admin/accounts/{code}/pii (dự kiến) — ADMIN, menu ADMIN_ACCOUNT
    public static final String ADMIN_ACCOUNT_READ_PII = "admin:account:read-pii";

    // PUT /api/auth/updateAccount — ADMIN, menu ADMIN_ACCOUNT
    public static final String ADMIN_ACCOUNT_STATUS_UPDATE = "admin:account:status:update";

    // Quản trị vai trò, quyền và menu (FR-ACC-12).
    // GET /api/admin/roles (dự kiến) — ADMIN, menu ADMIN_ROLE
    public static final String ADMIN_ROLE_SEARCH = "admin:role:search";

    // PUT /api/admin/accounts/{code}/roles (dự kiến) — ADMIN, menu ADMIN_ROLE
    public static final String ADMIN_ROLE_ASSIGN = "admin:role:assign";

    // POST/PUT/DELETE /api/admin/roles, /permissions, /menus (dự kiến) — ADMIN, menu ADMIN_ROLE
    public static final String ADMIN_ROLE_MANAGE = "admin:role:manage";
}
