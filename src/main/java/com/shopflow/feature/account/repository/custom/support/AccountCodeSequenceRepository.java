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

    // Lấy số tiếp theo trong sequence riêng của năm nghiệp vụ.
    public long nextValue(int year) {
        // Bước 1: Giới hạn năm để chỉ ghép số hợp lệ vào tên sequence trong SQL.
        if (year < 2000 || year > 9999) {
            throw new IllegalArgumentException("Năm không hợp lệ");
        }

        // Bước 2: Đọc giá trị tiếp theo từ sequence của năm.
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT NEXT VALUE FOR ShopFlow.seq_user_code_")
                .append(year);

        Number value = (Number) entityManager.createNativeQuery(sql.toString()).getSingleResult();

        // Bước 3: Chuẩn hóa kết quả JDBC về kiểu long.
        return value.longValue();
    }
}
