package com.sealease.user.model.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PermissionRequest {

    @NotNull(message = "Permission code is required")
    @NotEmpty(message = "Permission code cannot be empty")
    @Size(max = 50, message = "Permission code must be at most 50 characters")
    private String code;

    @NotNull(message = "Description is required")
    @NotEmpty(message = "Description cannot be empty")
    @Size(max = 250, message = "Description must be at most 250 characters")
    private String description;

}
