package com.sealease.user.controller;

import com.sealease.user.model.request.ModuleRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.ModuleResponse;
import com.sealease.user.service.interfaces.ModuleService;
import com.sealease.user.util.ResponseUtility;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@RequestMapping(path = "/module")
@RequiredArgsConstructor
@Slf4j
public class ModuleController {

    private final ModuleService moduleService;

    @PostMapping(path = "/add")
    @PreAuthorize("hasAuthority('MODULE_ADD')")
    public ResponseEntity<ApiResponse<String>> addModule(@Valid @RequestBody ModuleRequest request,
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

            ApiResponse<String> response = moduleService.addModule(request);

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

    @PutMapping(path = "/update/{id}")
    @PreAuthorize("hasAuthority('MODULE_UPDATE')")
    public ResponseEntity<ApiResponse<String>> updateModule(@PathVariable UUID id,
            @Valid @RequestBody ModuleRequest request,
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

            ApiResponse<String> response = moduleService.updateModule(id, request);

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

    @PatchMapping("/status/{id}")
    @PreAuthorize("hasAuthority('MODULE_DELETE')")
    public ResponseEntity<ApiResponse<String>> changeModuleStatus(@PathVariable UUID id,
            @RequestParam(defaultValue = "DELETED") String status) {
        try {

            ApiResponse<String> response = moduleService.changeModuleStatus(id, status);

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

    @GetMapping(path = "/get/{id}")
    @PreAuthorize("hasAuthority('MODULE_FETCH')")
    public ResponseEntity<ApiResponse<ModuleResponse>> getModule(@PathVariable UUID id) {
        try {

            ApiResponse<ModuleResponse> response = moduleService.getModule(id);

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

    @GetMapping(path = "/get")
    @PreAuthorize("hasAuthority('MODULE_FETCH')")
    public ResponseEntity<ApiResponse<List<ModuleResponse>>> getAllModules() {
        try {

            ApiResponse<List<ModuleResponse>> response = moduleService.getAllModules();

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }
}
