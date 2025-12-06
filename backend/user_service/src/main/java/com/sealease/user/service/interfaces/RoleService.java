package com.sealease.user.service.interfaces;

import com.sealease.user.model.request.RoleRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.RoleResponse;

import java.util.List;
import java.util.UUID;

public interface RoleService {

    ApiResponse<RoleResponse> addRole(RoleRequest request);

    ApiResponse<RoleResponse> updateRole(UUID id, RoleRequest request);

    ApiResponse<String> changeRoleStatus(UUID id, String status);

    ApiResponse<RoleResponse> getRole(UUID id);

    ApiResponse<List<RoleResponse>> getAllRoles();
}
