package com.shopflow.feature.account.mapper;

import com.shopflow.feature.account.entity.AuthRole;
import com.shopflow.feature.account.model.response.RoleDetailResponse;
import com.shopflow.feature.account.model.response.RoleResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor"
)
@Component
public class RoleMapperImpl implements RoleMapper {

    @Override
    public RoleResponse toRoleResponse(AuthRole role) {
        if ( role == null ) {
            return null;
        }

        RoleResponse roleResponse = new RoleResponse();

        roleResponse.setCode( role.getCode() );
        roleResponse.setRoleName( role.getRoleName() );
        roleResponse.setDescription( role.getDescription() );
        roleResponse.setCreatedBy( role.getCreatedBy() );
        roleResponse.setCreatedAt( role.getCreatedAt() );
        roleResponse.setUpdatedAt( role.getUpdatedAt() );

        return roleResponse;
    }

    @Override
    public RoleDetailResponse toRoleDetailResponse(AuthRole role) {
        if ( role == null ) {
            return null;
        }

        RoleDetailResponse roleDetailResponse = new RoleDetailResponse();

        roleDetailResponse.setCode( role.getCode() );
        roleDetailResponse.setRoleName( role.getRoleName() );
        roleDetailResponse.setDescription( role.getDescription() );

        return roleDetailResponse;
    }
}
