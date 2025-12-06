package com.sealease.user.controller;

import com.sealease.user.model.request.AuthRequest;
import com.sealease.user.model.request.RegisterUserRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.AuthResponse;
import com.sealease.user.service.interfaces.AuthService;
import com.sealease.user.util.ResponseUtility;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static com.sealease.user.constant.AppMessages.ERROR_MSG;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(path = "/register")
    public ResponseEntity<ApiResponse<String>> registerUser(@RequestBody RegisterUserRequest request) {

        try {
            ApiResponse<String> response = authService.registerUser(request);

            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody AuthRequest request,
            HttpServletRequest httpRequest) {
        try {
            ApiResponse<AuthResponse> response = authService.login(request);
            return ResponseEntity.status(response.getStatus()).body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));

        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@RequestBody Map<String, String> req) {

        String refreshToken = req.get("refreshToken");

        try {
            ApiResponse<AuthResponse> response = authService.refreshToken(refreshToken);
            return ResponseEntity.status(response.getStatus()).body(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseUtility.internalServerError(ERROR_MSG, e.getMessage()));

        }
    }

}
