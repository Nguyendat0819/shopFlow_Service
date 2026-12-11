package com.shopflow.feature.account.repository.custom;

// Chuẩn bị ghi nhật ký thay đổi role và các liên kết quyền trong cùng transaction.
public interface RoleAuditRepository {

    // TODO [Bước 3.16]: Tạo bảng audit với actor_user_code, object_type, object_code,
    // before_value, after_value và created_at.
    // void record(String actorUserCode, String objectType, String objectCode, String beforeValue, String afterValue);

    // TODO [Bước 3.17]: Ghi JSON trước/sau cho các liên kết role; không ghi token hoặc secret.
}
