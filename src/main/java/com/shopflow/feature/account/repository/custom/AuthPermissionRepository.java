package com.shopflow.feature.account.repository.custom;

import com.shopflow.common.persistence.BaseRepository;
import com.shopflow.feature.account.entity.AuthPermission;
import org.springframework.stereotype.Repository;

// Chuẩn bị truy vấn danh mục permission dùng bởi Permission API.
@Repository
public interface AuthPermissionRepository extends BaseRepository<AuthPermission, Long> {

    // TODO [Bước 3.5]: Thêm tìm kiếm phân trang permission đang hoạt động theo code và permission_name.
    // Page<AuthPermission> searchActive(String keyword, Pageable pageable);

    // TODO [Bước 3.6]: Thêm truy vấn bulk theo danh sách code để kiểm tra trước khi gán cho role.
    // List<AuthPermission> findActiveByCodeIn(Collection<String> permissionCodes);

    // TODO [Bước 3.7]: Chỉ cho xóa permission khi không còn role nào liên kết, kể cả role đã xóa mềm.
    // boolean isAssignedToAnyRole(String permissionCode);
}
