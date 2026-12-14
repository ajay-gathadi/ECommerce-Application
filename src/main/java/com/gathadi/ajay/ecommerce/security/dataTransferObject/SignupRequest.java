package com.gathadi.ajay.ecommerce.security.dataTransferObject;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class SignupRequest {
    @NotBlank(message = "Username is required")
    @Size(max = 10, message = "Username should not exceed 10 characters")
    private String username;

    @NotBlank(message = "Email is required")
    @Email
    @Size(max = 40, message = "Email should not exceed 40 characters")
    private String email;

    private Set<String> roles;

    @NotBlank(message = "Password is required")
    @Size(max = 15, message = "Password should not exceed 15 characters")
    private String password;
}
