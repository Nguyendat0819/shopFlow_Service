package com.shopflow.feature.account.repository.custom;

import com.shopflow.common.persistence.BaseRepository;
import com.shopflow.feature.account.entity.AuthRole;
import com.shopflow.feature.account.model.request.RoleSearchRequest;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface RoleSearchRepository  {

    // Truy vấn role theo bộ lọc/phân trang và trả entity để service ánh xạ thành DTO API.
    Page<AuthRole> searchRoles(RoleSearchRequest request);

}
