package com.gathadi.ajay.ecommerce.security.dataTransferObject;

import com.gathadi.ajay.ecommerce.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignupResponse {
    private Long id;
    private String username;
    private String email;
    private Set<Role> roles;
}
