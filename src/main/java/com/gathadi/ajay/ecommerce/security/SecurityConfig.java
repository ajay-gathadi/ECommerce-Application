package com.gathadi.ajay.ecommerce.security;

import com.gathadi.ajay.ecommerce.model.AppRole;
import com.gathadi.ajay.ecommerce.model.Role;
import com.gathadi.ajay.ecommerce.repository.RoleRepository;
import com.gathadi.ajay.ecommerce.security.jwt.AuthTokenFilter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final AuthenticationEntryPointJWT authenticationEntryPointJWT;
    private final AuthTokenFilter authTokenFilter;

    public SecurityConfig(AuthenticationEntryPointJWT authenticationEntryPointJWT, AuthTokenFilter authTokenFilter) {
        this.authenticationEntryPointJWT = authenticationEntryPointJWT;
        this.authTokenFilter = authTokenFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(currentRequest ->
                        currentRequest
                                .requestMatchers("/api/auth/**").permitAll()
                                .requestMatchers("/api/public/**").permitAll()
                                .requestMatchers(("/api/admin/**")).hasRole("ADMIN")
                                .requestMatchers("/error").permitAll()
                                .anyRequest().authenticated())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(currentSession ->
                        currentSession.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception.authenticationEntryPoint(authenticationEntryPointJWT));

        return httpSecurity.build();
    }

    @Bean
    public FilterRegistrationBean<AuthTokenFilter> filterBean() {
        FilterRegistrationBean<AuthTokenFilter> filterRegistrationBean = new FilterRegistrationBean<>(authTokenFilter);
        filterRegistrationBean.setEnabled(false);
        return filterRegistrationBean;
    }

    /**
     * Publishing the AuthenticationManager bean so that it can be used in the AuthenticationController for authenticating users during login.
     */
    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) throws Exception {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(daoAuthenticationProvider);
    }

    @Bean
    public CommandLineRunner insertRolesInDatabase(RoleRepository roleRepository) {
        return args -> {
            for (AppRole currentRole : AppRole.values()) {
                if (roleRepository.findRoleByRoleName(currentRole).isEmpty()) {
                    roleRepository.save(new Role(currentRole));
                }
            }
        };
    }
}
