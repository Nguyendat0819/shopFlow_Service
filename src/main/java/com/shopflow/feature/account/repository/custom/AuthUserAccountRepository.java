package com.shopflow.feature.account.repository.custom;

import com.shopflow.common.persistence.BaseRepository;
import com.shopflow.feature.account.entity.AuthUserAccount;
import com.shopflow.feature.account.model.response.RegisterResponse;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthUserAccountRepository extends BaseRepository<AuthUserAccount, Long> {

    // Kiểm tra username theo trạng thái xóa mềm được truyền vào.
    boolean existsByUsernameAndIsDeleted(String username, Integer isDeleted);

    // Kiểm tra email theo trạng thái xóa mềm được truyền vào.
    boolean existsByEmailAndIsDeleted(String email, Integer isDeleted);

    // Tìm tài khoản theo mã nghiệp vụ và trạng thái xóa mềm.
    Optional<AuthUserAccount> findByCodeAndIsDeleted(String code, Integer isDeleted);

    // Tìm tài khoản theo username và trạng thái xóa mềm.
    Optional<AuthUserAccount> findByUsernameAndIsDeleted(String username, Integer isDeleted);

    // TODO [Bước 3.1]: Bổ sung truy vấn role active và hợp permission hiệu lực theo user_code; không nhúng danh sách role vào JWT.
    // Lấy các role hiện tại để đưa vào access token và response profile.
    @Query(value = "SELECT role_code FROM ShopFlow.auth_user_role WHERE user_code = :userCode", nativeQuery = true)
    List<String> findRoleCodesByUserCode(@Param("userCode") String userCode);
}
