package com.shopflow.feature.account.repository.custom;

import com.shopflow.common.persistence.BaseRepository;
import com.shopflow.feature.account.entity.AuthRefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthRefreshTokenRepository extends BaseRepository<AuthRefreshToken, Long> {

    // Tìm refresh token theo hash và trạng thái xóa mềm.
    Optional<AuthRefreshToken> findByTokenHashAndIsDeleted(String tokenHash, Integer isDeleted);

    // Khóa dòng token để chỉ một request có thể xoay vòng refresh token tại một thời điểm.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select token from AuthRefreshToken token where token.tokenHash = :tokenHash and token.isDeleted = :isDeleted")
    Optional<AuthRefreshToken> findByTokenHashAndIsDeletedForUpdate(
            @Param("tokenHash") String tokenHash,
            @Param("isDeleted") Integer isDeleted);
}
