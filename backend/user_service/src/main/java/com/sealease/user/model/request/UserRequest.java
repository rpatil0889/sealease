package com.sealease.user.model.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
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
public class UserRequest {

    @NotNull(message = "First name is required")
    @NotEmpty(message = "First name cannot be empty")
    @Size(max = 50, message = "First name must be at most 50 characters")
    private String firstName;

    @NotNull(message = "Middle name is required")
    @NotEmpty(message = "Middle name cannot be empty")
    @Size(max = 50, message = "Middle name must be at most 50 characters")
    private String middleName;

    @NotNull(message = "Last name is required")
    @NotEmpty(message = "Last name cannot be empty")
    @Size(max = 50, message = "Last name must be at most 50 characters")
    private String lastName;

    @NotNull(message = "Email is required")
    @NotEmpty(message = "Email cannot be empty")
    @Email(message = "Email should be valid")
    private String email;

    @NotNull(message = "Mobile number is required")
    @NotEmpty(message = "Mobile number cannot be empty")
    @Size(max = 15, message = "Mobile number must be at most 15 characters")
    private String mobile;

    @Valid
    @NotNull(message = "Addresses cannot be null")
    @NotEmpty(message = "At least one address is required")
    private List<AddressRequest> addresses;

    @NotNull(message = "Roles cannot be null")
    @NotEmpty(message = "At least one role is required")
    private List<@NotEmpty(message = "Role cannot be empty") String> roles;


}
