package com.shopflow.feature.account.model.response;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleDetailResponse {
    String code;
    String roleName;
    String description;
}
