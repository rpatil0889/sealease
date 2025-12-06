package com.sealease.user.service.interfaces;

import com.sealease.user.model.request.AuthRequest;
import com.sealease.user.model.request.RegisterUserRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.AuthResponse;

public interface AuthService {

    ApiResponse<String> registerUser(RegisterUserRequest request);

    ApiResponse<AuthResponse> login(AuthRequest request);

    ApiResponse<AuthResponse>refreshToken(String refreshToken);
}
