package com.sealease.user.controller;

import com.sealease.user.model.request.PermissionRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.PermissionResponse;
import com.sealease.user.service.interfaces.PermissionService;
import com.sealease.user.util.ResponseUtility;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.sealease.user.constant.AppMessages.ERROR_MSG;

@RestController
@RequestMapping(path = "/permission")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService service;

    @PostMapping(path = "/add")
    @PreAuthorize("hasAuthority('PERMISSION_ADD')")
    ResponseEntity<ApiResponse<String>> addPermission(@Valid @RequestBody PermissionRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError fieldError : bindingResult.getFieldErrors()) {
                errors.put(fieldError.getField(), fieldError.getDefaultMessage());
            }

            return ResponseEntity.badRequest().body(
                    ResponseUtility.badRequest("Validation failed"));
        }

        try {
            ApiResponse<String> response = service.addPermission(request);
            return ResponseEntity.status(response.getStatus().value()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

    @PutMapping(path = "/update/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_UPDATE')")
    ResponseEntity<ApiResponse<String>> updatePermission(@PathVariable UUID id,
            @Valid @RequestBody PermissionRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError fieldError : bindingResult.getFieldErrors()) {
                errors.put(fieldError.getField(), fieldError.getDefaultMessage());
            }

            return ResponseEntity.badRequest().body(
                    ResponseUtility.badRequest("Validation failed"));
        }
        try {
            ApiResponse<String> response = service.updatePermission(id, request);
            return ResponseEntity.status(response.getStatus().value()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }

    }

    @PatchMapping(path = "/status/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_DELETE')")
    ResponseEntity<ApiResponse<String>> changePermissionStatus(@PathVariable UUID id,
            @RequestParam(defaultValue = "DELETED") String status) {

        try {
            ApiResponse<String> response = service.changePermissionStatus(id, status);
            return ResponseEntity.status(response.getStatus().value()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }

    }

    @GetMapping(path = "/get/{id}")
    @PreAuthorize("hasAuthority('PERMISSION_FETCH')")
    ResponseEntity<ApiResponse<PermissionResponse>> getPermission(@PathVariable UUID id) {

        try {
            ApiResponse<PermissionResponse> response = service.getPermission(id);
            return ResponseEntity.status(response.getStatus().value()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }

    }

    @GetMapping(path = "/get")
    @PreAuthorize("hasAuthority('PERMISSION_FETCH')")
    ResponseEntity<ApiResponse<List<PermissionResponse>>> getAllPermissions() {

        try {
            ApiResponse<List<PermissionResponse>> response = service.getAllPermissions();
            return ResponseEntity.status(response.getStatus().value()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }

    }
}
