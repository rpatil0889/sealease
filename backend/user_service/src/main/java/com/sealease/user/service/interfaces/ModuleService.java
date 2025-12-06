package com.sealease.user.service.interfaces;

import com.sealease.user.model.request.ModuleRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.ModuleResponse;

import java.util.List;
import java.util.UUID;

public interface ModuleService {

    ApiResponse<String> addModule(ModuleRequest request);

    ApiResponse<String> updateModule(UUID id, ModuleRequest request);

    ApiResponse<String> changeModuleStatus(UUID id,String status);

    ApiResponse<ModuleResponse> getModule(UUID id);

    ApiResponse<List<ModuleResponse>> getAllModules();
}
