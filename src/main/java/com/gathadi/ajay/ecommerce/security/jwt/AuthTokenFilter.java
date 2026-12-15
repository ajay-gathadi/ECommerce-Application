package com.gathadi.ajay.ecommerce.security.jwt;

import com.gathadi.ajay.ecommerce.security.services.UserDetailsServiceImplementation;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
public class AuthTokenFilter extends OncePerRequestFilter {
    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImplementation userDetailsServiceImplementation;

    public AuthTokenFilter(JwtUtils jwtUtils, UserDetailsServiceImplementation userDetailsServiceImplementation) {
        this.jwtUtils = jwtUtils;
        this.userDetailsServiceImplementation = userDetailsServiceImplementation;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //Look at the request, whether it is GET, POST..
        try {
            String jwt = extractJwtFromRequest(request);
            log.debug("AuthTokenFilter called for URI: {}, token present: {}", request.getRequestURI(), jwt != null);

            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                String username = jwtUtils.getUserNameFromJwtToken(jwt);
                log.debug("Username is: {}", username);

                UserDetails userDetails = userDetailsServiceImplementation.loadUserByUsername(username);
                log.debug("UserDetails is: {} {} {}", userDetails.getUsername(), userDetails.getPassword(), userDetails.getAuthorities());

                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                log.debug("Built the UsernamePasswordAuthenticationToken from userDetails, credentials=null and authorities");

                usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                log.debug("Attached the request's metadata");

                SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
                log.debug("Set the empty security context");

                securityContext.setAuthentication(usernamePasswordAuthenticationToken);
                log.debug("Authentication set with usernamePasswordAuthenticationToken");

                SecurityContextHolder.setContext(securityContext);
                log.debug("Context is set with securityContext");

            }
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e.getMessage());
        }
        filterChain.doFilter(request, response);
    }

    private String extractJwtFromRequest(HttpServletRequest request) {
        String token = jwtUtils.getJwtFromCookie(request);

        if (token != null && !token.isEmpty()) {
            log.debug("JWT token extracted from cookie: {}", token);
            return token;
        } else return jwtUtils.getJwtFromHeader(request);
    }

}
