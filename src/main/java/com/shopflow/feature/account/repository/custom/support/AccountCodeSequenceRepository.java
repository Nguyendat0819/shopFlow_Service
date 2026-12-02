package com.shopflow.feature.account.repository.custom.support;

import jakarta.persistence.EntityManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountCodeSequenceRepository {
    EntityManager entityManager;
    public long nextValue(int year) {
        if (year < 2000 || year > 9999) {
            throw new IllegalArgumentException("Năm không hợp lệ");
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT NEXT VALUE FOR ShopFlow.seq_user_code_")
                .append(year);

        Number value = (Number) entityManager.createNativeQuery(sql.toString()).getSingleResult();

        return value.longValue();
    }
}
