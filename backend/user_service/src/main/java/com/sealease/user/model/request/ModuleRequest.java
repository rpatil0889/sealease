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
public class ModuleRequest {

    @NotNull(message = "Module name is required")
    @NotEmpty(message = "Module name cannot be empty")
    @Size(max = 100, message = "Module name must be at most 100 characters")
    private String name;

    @Size(max = 250, message = "Description must be at most 250 characters")
    private String description;
}
