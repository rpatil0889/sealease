package com.sealease.user.controller;

import com.sealease.user.model.request.RoleRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.RoleResponse;
import com.sealease.user.service.interfaces.RoleService;
import com.sealease.user.util.ResponseUtility;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.sealease.user.constant.AppMessages.ERROR_MSG;

@RestController
@RequestMapping(path = "/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @PostMapping(path = "/add")
    @PreAuthorize("hasAuthority('ROLE_ADD')")
    public ResponseEntity<ApiResponse<RoleResponse>> createRole(@Valid @RequestBody RoleRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            String errors = bindingResult.getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining("; "));

            return ResponseEntity.badRequest().body(
                    ResponseUtility.badRequest("Validation failed: " + errors));
        }

        try {
            ApiResponse<RoleResponse> response = roleService.addRole(request);
            return ResponseEntity.status(response.getStatus().value()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

    @PutMapping(path = "/update/{id}")
    @PreAuthorize("hasAuthority('ROLE_UPDATE')")
    public ResponseEntity<ApiResponse<RoleResponse>> updateRole(@PathVariable UUID id,
            @Valid @RequestBody RoleRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            String errors = bindingResult.getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining("; "));

            return ResponseEntity.badRequest().body(
                    ResponseUtility.badRequest("Validation failed: " + errors));
        }

        try {
            ApiResponse<RoleResponse> response = roleService.updateRole(id, request);
            return ResponseEntity.status(response.getStatus().value()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

    @PatchMapping(path = "/status/{id}")
    @PreAuthorize("hasAuthority('ROLE_DELETE')")
    public ResponseEntity<ApiResponse<String>> changeRoleStatus(@PathVariable UUID id,
            @RequestParam(defaultValue = "DELETED") String status) {

        try {
            ApiResponse<String> response = roleService.changeRoleStatus(id, status);
            return ResponseEntity.status(response.getStatus().value()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

    @GetMapping(path = "/get/{id}")
    @PreAuthorize("hasAuthority('ROLE_FETCH')")
    public ResponseEntity<ApiResponse<RoleResponse>> getRole(@PathVariable UUID id) {

        try {
            ApiResponse<RoleResponse> response = roleService.getRole(id);
            return ResponseEntity.status(response.getStatus().value()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

    @GetMapping(path = "/get")
    @PreAuthorize("hasAuthority('ROLE_FETCH')")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() {

        try {
            ApiResponse<List<RoleResponse>> response = roleService.getAllRoles();
            return ResponseEntity.status(response.getStatus().value()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }
}
