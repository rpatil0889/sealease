package com.sealease.user.service.serviceImpl;

import com.sealease.user.enums.RoleStatus;
import com.sealease.user.model.entity.Module;
import com.sealease.user.model.entity.Permission;
import com.sealease.user.model.entity.Role;
import com.sealease.user.model.entity.RoleModulePermission;
import com.sealease.user.model.request.RoleRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.ModuleResponse;
import com.sealease.user.model.response.PermissionResponse;
import com.sealease.user.model.response.RoleResponse;
import com.sealease.user.repository.ModuleRepository;
import com.sealease.user.repository.PermissionRepository;
import com.sealease.user.repository.RoleRepository;
import com.sealease.user.service.interfaces.RoleService;
import com.sealease.user.util.ResponseUtility;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleServiceImpl implements RoleService {

        private final RoleRepository roleRepository;
        private final ModuleRepository moduleRepository;
        private final PermissionRepository permissionRepository;
        private final ModelMapper mapper;

        @Override
        public ApiResponse<RoleResponse> addRole(RoleRequest request) {

                if (roleRepository.findByName(request.getName()).isPresent()) {
                        return ApiResponse.<RoleResponse>builder()
                                        .status(HttpStatus.BAD_REQUEST)
                                        .message("Role already exists with name")
                                        .build();
                }

                Role role = Role.builder()
                                .name(request.getName().trim().toUpperCase())
                                .description(request.getDescription())
                                .status(RoleStatus.ACTIVE)
                                .build();

                Map<String, Module> moduleMap = getModuleMap(request);
                Map<String, Permission> permissionMap = getPermissionMap(request);

                List<RoleModulePermission> roleModulePermissions = buildRoleModulePermissions(request, role, moduleMap,
                                permissionMap);
                role.setModulePermissions(roleModulePermissions);
                role.setCreatedOn(Instant.now());

                Role savedRole = roleRepository.save(role);
                RoleResponse roleResponse = buildRoleResponse(savedRole, moduleMap, permissionMap);

                return ApiResponse.<RoleResponse>builder()
                                .status(HttpStatus.OK)
                                .message("Role created successfully")
                                .data(roleResponse)
                                .build();
        }

        @Override
        public ApiResponse<RoleResponse> updateRole(UUID id, RoleRequest request) {
                Optional<Role> optionalRole = roleRepository.findById(id);
                if (optionalRole.isEmpty()) {
                        return ResponseUtility.notFound("Role not found");
                }

                Role role = optionalRole.get();
                role.setName(request.getName().trim().toUpperCase());
                role.setDescription(request.getDescription());
                role.setUpdatedOn(Instant.now());

                Map<String, Module> moduleMap = getModuleMap(request);
                Map<String, Permission> permissionMap = getPermissionMap(request);

                List<RoleModulePermission> roleModulePermissions = buildRoleModulePermissions(request, role, moduleMap,
                                permissionMap);
                role.getModulePermissions().clear();
                role.getModulePermissions().addAll(roleModulePermissions);

                Role savedRole = roleRepository.save(role);
                RoleResponse roleResponse = buildRoleResponse(savedRole, moduleMap, permissionMap);

                return ResponseUtility.ok("Role updated successfully", roleResponse);
        }

        @Override
        public ApiResponse<String> changeRoleStatus(UUID id, String status) {
                if (!RoleStatus.isValidStatus(status)) {
                        return ResponseUtility.badRequest("Invalid status");
                }

                Optional<Role> optionalRole = roleRepository.findById(id);
                if (optionalRole.isEmpty()) {
                        return ResponseUtility.notFound("Role not found");
                }

                Role role = optionalRole.get();
                role.setStatus(RoleStatus.valueOf(status));
                role.setUpdatedOn(Instant.now());
                roleRepository.save(role);

                return ResponseUtility.ok("Role status updated successfully");
        }

        @Override
        public ApiResponse<RoleResponse> getRole(UUID id) {
                Optional<Role> optionalRole = roleRepository.findById(id);
                if (optionalRole.isEmpty()) {
                        return ResponseUtility.notFound("Role not found");
                }

                Role role = optionalRole.get();

                Map<String, Module> moduleMap = role.getModulePermissions().stream()
                                .map(RoleModulePermission::getModule)
                                .distinct()
                                .collect(Collectors.toMap(Module::getName, m -> m));

                Map<String, Permission> permissionMap = role.getModulePermissions().stream()
                                .map(RoleModulePermission::getPermission)
                                .distinct()
                                .collect(Collectors.toMap(Permission::getCode, p -> p));

                RoleResponse roleResponse = buildRoleResponse(role, moduleMap, permissionMap);
                return ResponseUtility.ok("Role fetched successfully", roleResponse);
        }

        @Override
        public ApiResponse<List<RoleResponse>> getAllRoles() {
                List<Role> roles = roleRepository.findAll();

                List<RoleResponse> responses = roles.stream()
                                .map(role -> {
                                        Map<String, Module> moduleMap = role.getModulePermissions().stream()
                                                        .map(RoleModulePermission::getModule)
                                                        .distinct()
                                                        .collect(Collectors.toMap(Module::getName, m -> m));

                                        Map<String, Permission> permissionMap = role.getModulePermissions().stream()
                                                        .map(RoleModulePermission::getPermission)
                                                        .distinct()
                                                        .collect(Collectors.toMap(Permission::getCode, p -> p));

                                        return buildRoleResponse(role, moduleMap, permissionMap);
                                })
                                .toList();

                return ResponseUtility.ok("Roles fetched successfully", responses);
        }

        private Map<String, Module> getModuleMap(RoleRequest request) {
                List<String> moduleNames = request.getModulePermissionRequest().stream()
                                .map(RoleRequest.ModulePermissionRequest::getModule)
                                .filter(Objects::nonNull)
                                .distinct()
                                .toList();

                List<Module> modules = moduleRepository.findByNameIn(moduleNames);
                return modules.stream().collect(Collectors.toMap(Module::getName, m -> m));
        }

        private Map<String, Permission> getPermissionMap(RoleRequest request) {
                List<String> permissionCodes = request.getModulePermissionRequest().stream()
                                .flatMap(mpr -> mpr.getPermissions().stream())
                                .filter(Objects::nonNull)
                                .distinct()
                                .toList();

                List<Permission> permissions = permissionRepository.findByCodeIn(permissionCodes);
                return permissions.stream().collect(Collectors.toMap(Permission::getCode, p -> p));
        }

        private List<RoleModulePermission> buildRoleModulePermissions(
                        RoleRequest request,
                        Role role,
                        Map<String, Module> moduleMap,
                        Map<String, Permission> permissionMap) {
                return request.getModulePermissionRequest().stream()
                                .filter(Objects::nonNull)
                                .flatMap(mpReq -> {
                                        Module module = mpReq.getModule() != null ? moduleMap.get(mpReq.getModule())
                                                        : null;
                                        if (module == null)
                                                return Stream.empty();

                                        return mpReq.getPermissions().stream()
                                                        .filter(Objects::nonNull)
                                                        .map(permissionMap::get)
                                                        .filter(Objects::nonNull)
                                                        .map(permission -> RoleModulePermission.builder()
                                                                        .module(module)
                                                                        .permission(permission)
                                                                        .role(role)
                                                                        .build());
                                })
                                .toList();
        }

        private RoleResponse buildRoleResponse(Role role, Map<String, Module> moduleMap,
                        Map<String, Permission> permissionMap) {

                RoleResponse roleResponse = mapper.map(role, RoleResponse.class);

                // Pre-map ModuleResponse
                Map<UUID, ModuleResponse> moduleResponseMap = moduleMap.values().stream()
                                .collect(Collectors.toMap(Module::getId, m -> mapper.map(m, ModuleResponse.class)));

                // Pre-map PermissionResponse
                Map<UUID, PermissionResponse> permissionResponseMap = permissionMap.values().stream()
                                .collect(Collectors.toMap(Permission::getId,
                                                p -> mapper.map(p, PermissionResponse.class)));

                List<RoleResponse.ModulePermissionResponse> modulePermissions = role.getModulePermissions().stream()
                                .collect(Collectors.groupingBy(rmp -> rmp.getModule().getId()))
                                .entrySet().stream()
                                .map(entry -> {
                                        RoleResponse.ModulePermissionResponse mpResponse = new RoleResponse.ModulePermissionResponse();
                                        mpResponse.setModule(moduleResponseMap.get(entry.getKey()));

                                        List<PermissionResponse> permissions = entry.getValue().stream()
                                                        .map(rmp -> permissionResponseMap
                                                                        .get(rmp.getPermission().getId()))
                                                        .toList();

                                        mpResponse.setPermission(permissions);
                                        return mpResponse;
                                })
                                .toList();

                roleResponse.setModulePermission(modulePermissions);
                return roleResponse;
        }
}
