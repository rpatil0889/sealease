package com.sealease.user.service.interfaces;

import com.sealease.user.model.request.PermissionRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.PermissionResponse;

import java.util.List;
import java.util.UUID;

public interface PermissionService {

    ApiResponse<String> addPermission(PermissionRequest request);

    ApiResponse<String> updatePermission(UUID id, PermissionRequest request);

    ApiResponse<String> changePermissionStatus(UUID id, String status);

    ApiResponse<PermissionResponse> getPermission(UUID id);

    ApiResponse<List<PermissionResponse>> getAllPermissions();
}
