package com.shopflow.feature.account.repository.custom.impl;

import com.shopflow.common.persistence.NativeQuerySupport;
import com.shopflow.feature.account.constant.AccountConst;
import com.shopflow.feature.account.entity.AuthRole;
import com.shopflow.feature.account.model.request.RoleSearchRequest;
import com.shopflow.feature.account.repository.custom.RoleSearchRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
public class RoleSearchRepositoryImpl extends NativeQuerySupport implements RoleSearchRepository {

    // Lọc role còn hiệu lực theo mã/tên và trả về trang có thứ tự mặc định mới nhất trước.
    @Override
    public Page<AuthRole> searchRoles(RoleSearchRequest request) {
        StringBuilder sql = new StringBuilder("""
                SELECT r.code,r.role_name,r.description,r.created_by,r.created_at,r.updated_at
                FROM ShopFlow.auth_role r
                WHERE r.is_deleted = :isDeleted
                """);
        Map<String, Object> params = new HashMap<>();
        // Named parameter giữ dữ liệu lọc tách khỏi câu SQL.
        params.put("isDeleted", AccountConst.NOT_DELETED);

        // Bước 1: Mã role được so khớp chính xác khi client có truyền giá trị.
        if (request.getCode() != null && !request.getCode().isBlank()) {
            sql.append(" AND r.code = :code");
            params.put("code", request.getCode().trim());
        }

        // Bước 2: Tên role được tìm một phần, không phân biệt hoa thường; ký tự LIKE được escape.
        if (request.getRoleName() != null && !request.getRoleName().isBlank()) {
            sql.append(" AND LOWER(r.role_name) LIKE LOWER(:roleName)");
            params.put("roleName", appendLikeEscapee(request.getRoleName()));
        }

        // Bước 3: Hàm dùng chung áp dụng page/sort của PageDto và tạo kết quả phân trang.
        return getListPagination(sql.toString(), params, request, AuthRole.class, "createdAt DESC");
    }
}
