package com.shopflow.feature.account.controller;

import com.shopflow.common.response.ApiResponse;
import com.shopflow.common.response.ApiResponseFactory;
import com.shopflow.common.response.PageResponse;
import com.shopflow.feature.account.controller.api.RoleAdminApi;
import com.shopflow.feature.account.model.request.RoleCreateRequest;
import com.shopflow.feature.account.model.request.RoleSearchRequest;
import com.shopflow.feature.account.model.request.RoleUpdateRequest;
import com.shopflow.feature.account.model.response.RoleDetailResponse;
import com.shopflow.feature.account.model.response.RoleResponse;
import com.shopflow.feature.account.service.RoleManagementService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.RestController;

// TODO [Bước 2.11]: Tạo @RestController implements RoleAdminApi sau khi hoàn thiện request/response DTO.
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class RoleAdminController implements RoleAdminApi {
    ApiResponseFactory apiResponseFactory;
    RoleManagementService roleManagementService;

    // Chuyển request đã kiểm tra cho service và bọc trang kết quả theo hợp đồng ApiResponse.
    @Override
    public ApiResponse<PageResponse<RoleResponse>> searchRoles(RoleSearchRequest request) {
        return apiResponseFactory.success(roleManagementService.searchRoles(request));
    }

    // Chuyển mã role cho service và bọc kết quả chi tiết trong ApiResponse.
    @Override
    public ApiResponse<RoleDetailResponse> getDetailRole(String code) {
        return apiResponseFactory.success(roleManagementService.getDetailRole(code));
    }

    @Override
    public ApiResponse<RoleResponse> createRole(RoleCreateRequest request) {
        return apiResponseFactory.success(roleManagementService.createRole(request));
    }

    // Chuyển yêu cầu cập nhật role cho service và bọc kết quả trong ApiResponse.
    @Override
    public ApiResponse<RoleResponse> updateRole(String code, RoleUpdateRequest request) {
        return apiResponseFactory.success(roleManagementService.updateRole(code, request));
    }

    // Chuyển yêu cầu xóa role cho service và bọc kết quả trong ApiResponse.
    @Override
    public ApiResponse<RoleResponse> deleteRole(String code) {
        return apiResponseFactory.success(roleManagementService.deleteRole(code));
    }

    // TODO [Bước 2.12]: Tiêm RoleManagementService và ApiResponseFactory bằng constructor injection.
    // TODO [Bước 2.13]: Chuyển request sang service và bọc kết quả bằng ApiResponseFactory; không đặt nghiệp vụ tại controller.
}
