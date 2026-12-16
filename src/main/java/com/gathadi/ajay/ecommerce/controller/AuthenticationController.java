package com.gathadi.ajay.ecommerce.controller;

import com.gathadi.ajay.ecommerce.dataTransferObjects.APIResponse;
import com.gathadi.ajay.ecommerce.exceptions.APIException;
import com.gathadi.ajay.ecommerce.model.AppRole;
import com.gathadi.ajay.ecommerce.model.Role;
import com.gathadi.ajay.ecommerce.model.User;
import com.gathadi.ajay.ecommerce.repository.RoleRepository;
import com.gathadi.ajay.ecommerce.repository.UserRepository;
import com.gathadi.ajay.ecommerce.security.dataTransferObject.LoginRequest;
import com.gathadi.ajay.ecommerce.security.dataTransferObject.LoginResponse;
import com.gathadi.ajay.ecommerce.security.dataTransferObject.SignupRequest;
import com.gathadi.ajay.ecommerce.security.dataTransferObject.SignupResponse;
import com.gathadi.ajay.ecommerce.security.jwt.JwtUtils;
import com.gathadi.ajay.ecommerce.security.services.UserDetailsImplementation;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    AuthenticationController(AuthenticationManager authenticationManager, JwtUtils jwtUtils, UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
        String username = signupRequest.getUsername();
        String email = signupRequest.getEmail();
        Set<String> roles = signupRequest.getRoles();
        String password = signupRequest.getPassword();

        if (userRepository.existsByUsername(username)) {
            throw new APIException("Username is already taken!", HttpStatus.BAD_REQUEST);
        }

        if (userRepository.existsByEmail(email)) {
            throw new APIException("Provided email already exists in the System.", HttpStatus.BAD_REQUEST);
        }


        User user = new User(username, email, passwordEncoder.encode(password));

        Set<Role> roleSet = new HashSet<>();

        if (roles == null || roles.isEmpty()) {
            Role userRole = roleRepository.findRoleByRoleName(AppRole.ROLE_USER)
                    .orElseThrow(() ->
                            new APIException(
                                    "User role not found in the database. Please contact the administrator.",
                                    HttpStatus.NOT_FOUND)
                    );
            roleSet.add(userRole);
        } else {
            for (String currentRole : roles) {
                switch (currentRole) {
                    case "user" -> {
                        Role userRole = roleRepository.findRoleByRoleName(AppRole.ROLE_USER)
                                .orElseThrow(() ->
                                        new APIException(
                                                "User role not found in the database. Please contact the administrator.",
                                                HttpStatus.NOT_FOUND)
                                );
                        roleSet.add(userRole);
                    }
                    case "admin" -> {
                        Role admin = roleRepository.findRoleByRoleName(AppRole.ROLE_ADMIN)
                                .orElseThrow(() ->
                                        new APIException(
                                                "Admin role not found in the database. Please contact the administrator.",
                                                HttpStatus.NOT_FOUND)
                                );
                        roleSet.add(admin);
                    }
                    case "seller" -> {
                        Role seller = roleRepository.findRoleByRoleName(AppRole.ROLE_SELLER)
                                .orElseThrow(() ->
                                        new APIException(
                                                "Seller role not found in the database. Please contact the administrator.",
                                                HttpStatus.NOT_FOUND)
                                );
                        roleSet.add(seller);
                    }
                    default -> {
                        throw new APIException("You have provided an invalid role: " + currentRole, HttpStatus.BAD_REQUEST);

                    }
                }
            }
        }
        log.info(user.toString());
        user.setRoles(roleSet);
        userRepository.save(user);
        log.info("After saving the user: {}", user.toString());
        return new ResponseEntity<>(new SignupResponse(user.getUserId(), user.getUsername(), user.getEmail(), user.getRoles()), HttpStatus.CREATED);
    }

    @PostMapping("/signin")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication unAuthenticatedRequest = UsernamePasswordAuthenticationToken.unauthenticated(loginRequest.getUsername(), loginRequest.getPassword());
        Authentication authenticatedRequest = this.authenticationManager.authenticate(unAuthenticatedRequest);

        UserDetailsImplementation user = (UserDetailsImplementation) authenticatedRequest.getPrincipal();
        ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(user);

        List<String> roles = new ArrayList<>();
        for (GrantedAuthority authority : user.getAuthorities()) {
            roles.add(authority.getAuthority());
        }
        log.debug("Roles of the user: {}", roles);


        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                .body(new LoginResponse(user.getId(), user.getUsername(), user.getEmail(), roles));

    }

    @PostMapping("/signout")
    public ResponseEntity<APIResponse> signout() {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, jwtUtils.cleanCookie().toString())
                .body(new APIResponse("You've been signed out!", true));
    }

    @GetMapping("/user")
    public ResponseEntity<LoginResponse> getUserDetails(Authentication authentication) {

        if (authentication != null) {
            UserDetailsImplementation userDetails = (UserDetailsImplementation) authentication.getPrincipal();

            List<String> roles = new ArrayList<>();
            for (GrantedAuthority authority : userDetails.getAuthorities()) {
                roles.add(authority.getAuthority());
            }
            return new ResponseEntity<>(new LoginResponse(userDetails.getId(), userDetails.getUsername(), userDetails.getEmail(), roles), HttpStatus.OK);
        } else {
            throw new APIException("User is not authenticated.", HttpStatus.UNAUTHORIZED);
        }
    }
}
