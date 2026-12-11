package com.shopflow.feature.account.model.request;

import com.shopflow.common.persistence.dto.PageDto;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleSearchRequest extends PageDto {

    // Lọc chính xác theo mã role; bỏ trống để không giới hạn theo mã.
    @Size(max = 50, message = "Mã vai trò không được vượt quá 50 ký tự")
    String code;

    // Lọc một phần tên role; bỏ trống để không giới hạn theo tên.
    @Size(max = 100, message = "Tên vai trò không được vượt quá 100 ký tự")
    String roleName;
}
