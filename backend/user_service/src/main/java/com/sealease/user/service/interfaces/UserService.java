package com.sealease.user.service.interfaces;

import com.sealease.user.model.request.UserRequest;
import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.model.response.UserResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface UserService {

    ApiResponse<String> addUser(UserRequest request);

    ApiResponse<String> updateUser(UUID id, UserRequest request);

    ApiResponse<String> changeUserStatus(UUID id,String status);

    ApiResponse<UserResponse> getUser(UUID id);

    ApiResponse<List<UserResponse>> getAllUsers();

    ApiResponse<Page<UserResponse>> getUsersPaginated(int page, int size, String keyword);
}
