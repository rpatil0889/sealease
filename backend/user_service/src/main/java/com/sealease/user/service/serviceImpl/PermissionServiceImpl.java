package com.sealease.user.service.serviceImpl;

import com.sealease.user.enums.PermissionStatus;
import com.sealease.user.model.entity.Permission;
import com.sealease.user.model.request.PermissionRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.PermissionResponse;
import com.sealease.user.repository.PermissionRepository;
import com.sealease.user.service.interfaces.PermissionService;
import com.sealease.user.util.ResponseUtility;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final ModelMapper mapper;

    @Override
    public ApiResponse<String> addPermission(PermissionRequest request) {

        Optional<Permission> optionalPermission = permissionRepository.findByCode(request.getCode());

        if (optionalPermission.isPresent())
            return ResponseUtility.badRequest("Permission is already exits with code");

        Permission permission = Permission.builder()
                .code(request.getCode().trim().toUpperCase())
                .status(PermissionStatus.ACTIVE)
                .description(request.getDescription())
                .build();
        permission.setCreatedOn(Instant.now());
        permissionRepository.save(permission);

        return ResponseUtility.ok("Permission successfully added");
    }

    @Override
    public ApiResponse<String> updatePermission(UUID id, PermissionRequest request) {

        Optional<Permission> optionalPermission = permissionRepository.findById(id);
        if (optionalPermission.isEmpty())
            return ResponseUtility.notFound("Permission not found");

        Permission permission = optionalPermission.get();
        permission.setCode(request.getCode().trim().toUpperCase());
        permission.setDescription(request.getDescription());
        permission.setUpdatedOn(Instant.now());
        permissionRepository.save(permission);

        return ResponseUtility.ok("Permission successfully updated");
    }

    @Override
    public ApiResponse<String> changePermissionStatus(UUID id, String status) {

        if (!PermissionStatus.isValidStatus(status.trim().toUpperCase()))
            return ResponseUtility.badRequest("Permission status is not valid");

        Optional<Permission> optionalPermission = permissionRepository.findById(id);

        if (optionalPermission.isEmpty())
            return ResponseUtility.notFound("Permission not found");

        Permission permission = optionalPermission.get();
        permission.setStatus(PermissionStatus.valueOf(status.trim().toUpperCase()));
        permission.setUpdatedOn(Instant.now());
        permissionRepository.save(permission);

        return ResponseUtility.ok("Permission status successfully updated to " + status);
    }

    @Override
    public ApiResponse<PermissionResponse> getPermission(UUID id) {

        Optional<Permission> optionalPermission = permissionRepository.findById(id);

        if (optionalPermission.isEmpty())
            return ResponseUtility.ok("Permission successfully fetched", null);

        Permission permission = optionalPermission.get();
        PermissionResponse response = mapper.map(permission, PermissionResponse.class);

        return ResponseUtility.ok("Permission successfully fetched", response);
    }

    @Override
    public ApiResponse<List<PermissionResponse>> getAllPermissions() {

        List<Permission> permissionList = permissionRepository.findAll();
        List<PermissionResponse> response = permissionList.stream()
                .map(permission -> mapper.map(permission, PermissionResponse.class)).toList();

        return ResponseUtility.ok("Permission List fetched successfully", response);
    }
}
