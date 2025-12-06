package com.sealease.user.controller;

import com.sealease.user.model.request.UserRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.UserResponse;
import com.sealease.user.service.interfaces.UserService;
import com.sealease.user.util.ResponseUtility;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.sealease.user.constant.AppMessages.ERROR_MSG;

@RestController
@RequestMapping(path = "/user")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping(path = "/add")
    @PreAuthorize("hasAuthority('USER_ADD')")
    public ResponseEntity<ApiResponse<String>> addUser(@Valid @RequestBody UserRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = bindingResult.getFieldErrors().stream()
                    .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));

            return ResponseEntity.badRequest().body(
                    ResponseUtility.badRequest("Validation failed"));
        }

        try {
            ApiResponse<String> response = userService.addUser(request);

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));

        }

    }

    @PutMapping(path = "/update/{id}")
    @PreAuthorize("hasAuthority('USER_UPDATE')")
    public ResponseEntity<ApiResponse<String>> updateUser(@PathVariable UUID id,
            @Valid @RequestBody UserRequest request,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = bindingResult.getFieldErrors().stream()
                    .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));

            return ResponseEntity.badRequest().body(
                    ResponseUtility.badRequest("Validation failed"));
        }

        try {
            ApiResponse<String> response = userService.updateUser(id, request);

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));

        }

    }

    @PatchMapping(path = "/status/{id}")
    @PreAuthorize("hasAuthority('USER_DELETE')")
    public ResponseEntity<ApiResponse<String>> updateUserStatus(@PathVariable UUID id,
            @RequestParam String status) {

        try {
            ApiResponse<String> response = userService.changeUserStatus(id, status);

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));

        }

    }

    @GetMapping(path = "/get/{id}")
    @PreAuthorize("hasAuthority('USER_FETCH')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable UUID id) {

        try {
            ApiResponse<UserResponse> response = userService.getUser(id);

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));

        }

    }

    @GetMapping(path = "/get")
    @PreAuthorize("hasAuthority('USER_FETCH')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {

        try {
            ApiResponse<List<UserResponse>> response = userService.getAllUsers();

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));

        }

    }

    @GetMapping("/page")
    @PreAuthorize("hasAuthority('USER_FETCH')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {

        try {
            ApiResponse<Page<UserResponse>> response = userService.getUsersPaginated(page, size, keyword);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

}
