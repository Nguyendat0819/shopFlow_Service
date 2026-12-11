package com.shopflow.feature.account.mapper;

import com.shopflow.feature.account.entity.AuthRole;
import com.shopflow.feature.account.model.response.RoleDetailResponse;
import com.shopflow.feature.account.model.response.RoleResponse;
import org.mapstruct.Mapper;

// Chuẩn bị ánh xạ dữ liệu role; response chi tiết cần kèm các permission được gán cho role.
@Mapper(componentModel = "spring")
public interface RoleMapper {

    // TODO [Bước 2.20]: Tạo mapper MapStruct riêng cho AuthRole và response của Role API.
     RoleResponse toRoleResponse(AuthRole role);
    RoleDetailResponse toRoleDetailResponse(AuthRole role);
    // RoleDetailResponse toRoleDetailResponse(
    //         AuthRole role, List<PermissionResponse> permissions, List<MenuResponse> menus);
}
