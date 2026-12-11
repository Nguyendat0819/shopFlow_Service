package com.shopflow.feature.account.model.response;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleResponse {
    String code;
    String roleName;
    String description;
    String createdBy;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
