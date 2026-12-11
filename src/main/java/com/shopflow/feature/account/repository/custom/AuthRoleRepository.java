package com.shopflow.feature.account.repository.custom;

import com.shopflow.common.persistence.BaseRepository;
import com.shopflow.feature.account.entity.AuthRole;
import com.shopflow.feature.account.model.response.RoleResponse;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// Chuẩn bị truy vấn tìm kiếm và kiểm soát vòng đời role theo FR-ACC-04.
@Repository
public interface AuthRoleRepository extends BaseRepository<AuthRole, Long> {

    boolean existsByCodeAndIsDeleted(String code, Integer isDeleted);

    Optional<AuthRole> findByCodeAndIsDeleted(String code, Integer isDeleted);

    boolean existsByRoleNameAndIsDeleted(String roleName, Integer isDeleted);

    // TODO [Bước 3.2]: Thêm truy vấn phân trang theo code/role_name, mặc định lọc is_deleted = 0 và escape ký tự LIKE.
    // Page<AuthRole> searchActive(String keyword, Pageable pageable);

    // TODO [Bước 3.3]: Thêm truy vấn lấy role kèm permission/menu và truy vấn đếm user_code bị ảnh hưởng khi vô hiệu hóa.
    // Optional<AuthRole> findActiveByCode(String roleCode);
    // long countAssignedAccounts(String roleCode);

    // TODO [Bước 3.4]: Khóa role ADMIN và kiểm tra role_code có chứa admin:role:assign trước khi vô hiệu hóa.
}
