package com.gathadi.ajay.ecommerce.security.jwt;

import com.gathadi.ajay.ecommerce.security.services.UserDetailsImplementation;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.HexFormat;

@Component
@Slf4j
public class JwtUtils {

    @Value(value = "${ecommerce.app.jwtSecret}")
    private String jwtSecret;

    @Value(value = "${ecommerce.app.jwtExpirationMs}")
    private long jwtExpirationMs;

    @Value(value = "${ecommerce.app.cookieName}")
    private String cookieName;

    /**
     * Parses the jwtSecret String and generates the bytes[] array which CPU can understand
     *
     * @return byte array
     */
    private Key key() {
        return Keys.hmacShaKeyFor(HexFormat.of().parseHex(jwtSecret));
    }

    public String getJwtFromCookie(HttpServletRequest httpServletRequest) {
        log.debug("The HttpServletRequest is: {}", httpServletRequest);
        Cookie cookie = WebUtils.getCookie(httpServletRequest, cookieName);

        if (cookie != null)
            return cookie.getValue();
        return null;
    }

    public ResponseCookie generateJwtCookie(UserDetailsImplementation userDetailsImplementation) {
        String jwt = generateJwtTokenFromUsername(userDetailsImplementation.getUsername());

        return ResponseCookie.from(cookieName, jwt)
                .path("/api")
                .maxAge(jwtExpirationMs / 1000)
                .secure(false)
                .httpOnly(true)
                .build();
    }

    public String getJwtFromHeader(HttpServletRequest request) {
        log.info("The HttpServletRequest is: {}", request);
        // 1. Read the 'Authorization' header from the request
        String header = request.getHeader("Authorization");
        log.debug("Authorization Header: {}", header);

        // 2. Check for non-null and "Bearer " prefix
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    public String generateJwtTokenFromUsername(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        // Build the token using JJWT's builder pattern.
        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key())
                .compact();
    }

    public ResponseCookie cleanCookie() {
        return ResponseCookie.from(cookieName, null)
                .path("/api")
                .maxAge(0)
                .secure(false)
                .httpOnly(true)
                .build();
    }

    public String generateJwtToken(Authentication authentication) {
        log.debug("[generateJwtToken]");
        // 1: Extract the authenticated user's details (Spring stores the logged-in user inside the 'principal'
        UserDetailsImplementation userPrincipal = (UserDetailsImplementation) authentication.getPrincipal();

        return generateJwtTokenFromUsername(userPrincipal.getUsername());
    }

    public boolean validateJwtToken(String authToken) {
        log.debug("[validateJwtToken]");
        try {
            Jwts.parser()
                    .verifyWith((SecretKey) key())
                    .build()
                    .parseSignedClaims(authToken);
            return true;
        } catch (MalformedJwtException malformedJwtException) {
            log.error("Invalid JWT Token: {}", malformedJwtException.getMessage());
        } catch (ExpiredJwtException expiredJwtException) {
            log.error("JWT Token is expired: {}", expiredJwtException.getMessage());
        } catch (UnsupportedJwtException unsupportedJwtException) {
            log.error("JWT token is unsupported: {}", unsupportedJwtException.getMessage());
        } catch (IllegalArgumentException illegalArgumentException) {
            log.error("JWT Claims string is empty: {}", illegalArgumentException.getMessage());
        }

        return false;
    }

    public String getUserNameFromJwtToken(String token) {
        log.info("[getUserNameFromJwtToken]");
        return Jwts.parser()
                .verifyWith((SecretKey) key())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
