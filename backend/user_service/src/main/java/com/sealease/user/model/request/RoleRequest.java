package com.sealease.user.model.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoleRequest {

    @NotNull(message = "Role name is required")
    @NotEmpty(message = "Role name cannot be empty")
    @Size(max = 100, message = "Role name must be at most 100 characters")
    private String name;

    @Size(max = 250, message = "Description must be at most 250 characters")
    private String description;

    @NotNull(message = "Module-permissions cannot be null")
    @NotEmpty(message = "At least one module-permission entry is required")
    @Valid
    private List<ModulePermissionRequest> modulePermissionRequest;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ModulePermissionRequest {

        @NotNull(message = "Module name cannot be null")
        @NotEmpty(message = "Module name cannot be empty")
        private String module;

        @NotNull(message = "Permissions cannot be null")
        @NotEmpty(message = "At least one permission is required")
        private List<@NotEmpty(message = "Permission code cannot be empty") String> permissions;
    }
}
