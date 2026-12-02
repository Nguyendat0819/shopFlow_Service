package com.shopflow.feature.account.repository.custom;

import com.shopflow.common.persistence.BaseRepository;
import com.shopflow.feature.account.entity.AuthUserAccount;
import com.shopflow.feature.account.model.response.RegisterResponse;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthUserAccountRepository extends BaseRepository<AuthUserAccount, Long> {

    boolean existsByUsernameAndIsDeleted(String username, Integer isDeleted);

    boolean existsByEmailAndIsDeleted(String email, Integer isDeleted);

    Optional<AuthUserAccount> findByCodeAndIsDeleted(String code, Integer isDeleted);
}
