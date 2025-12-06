package com.sealease.user.model.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.sealease.user.constant.ApplicationConstant.PASSWORD_REGEX;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterUserRequest {

    @NotNull(message = "First name is required")
    @NotEmpty(message = "First name cannot be empty")
    @Size(max = 50, message = "First name must be at most 50 characters")
    private String firstName;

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

    @NotNull(message = "Password is required")
    @NotEmpty(message = "Password cannot be empty")
    @Pattern(
            regexp = PASSWORD_REGEX,
            message = "Password must be 8-12 characters long, contain at least 1 uppercase letter, 1 number, and 1 special character"
    )
    private String password;


    private String referralCode;


}
