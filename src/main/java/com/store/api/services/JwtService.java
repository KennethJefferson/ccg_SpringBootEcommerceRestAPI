package com.store.api.services;

import com.store.api.config.JwtConfig;
import com.store.api.entities.Role;
import com.store.api.entities.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JwtService - Service for JWT token generation, validation, and claims extraction.
 *
 * As explained in lesson 49 (Authentication Methods):
 * "The server validates credentials and generates a token. Think of this token like a passport.
 * It contains everything needed to identify the user and prove they are authenticated."
 *
 * As explained in lesson 61 (Exercise - Enhancing the JWT Payload):
 * "You should use the users ID as the subject. Looking up users by ID is faster
 * and more efficient because IDs are usually the primary key and indexed in the database.
 * Then add the users name and email as claims."
 *
 * Lesson 64 (Externalizing JWT Configuration):
 * "A better approach is to move this value into our application configuration
 * so we can manage it from a single place."
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtConfig jwtConfig;

    // ==================== Token Generation (User-based) ====================

    /**
     * Generate an access token for a user.
     *
     * As explained in lesson 63:
     * "Our access token should be short lived, typically 15 minutes or less.
     * In this application, lets expire our access tokens after 5 minutes."
     *
     * @param user The user to create token for
     * @return The generated access token
     */
    public String generateAccessToken(User user) {
        return generateToken(user, jwtConfig.getAccessTokenExpiration());
    }

    /**
     * Generate a refresh token for a user.
     *
     * As explained in lesson 62 (Understanding Refresh Tokens):
     * "The refresh token is used to get a new access token when the current one expires.
     * Its just another JSON web token, but its long lived, usually valid for 7 days or more."
     *
     * @param user The user to create token for
     * @return The generated refresh token
     */
    public String generateRefreshToken(User user) {
        return generateToken(user, jwtConfig.getRefreshTokenExpiration());
    }

    /**
     * Generate a JWT token with the specified expiration.
     *
     * @param user              The user to create token for
     * @param expirationSeconds Token expiration time in seconds
     * @return The generated JWT token
     */
    private String generateToken(User user, int expirationSeconds) {
        long nowMillis = System.currentTimeMillis();
        long expirationMillis = nowMillis + (expirationSeconds * 1000L);

        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("email", user.getEmail())
                .claim("name", user.getFullName())
                .claim("role", user.getRole().name())
                .issuedAt(new Date(nowMillis))
                .expiration(new Date(expirationMillis))
                .signWith(jwtConfig.getSecretKey(), Jwts.SIG.HS256)
                .compact();
    }

    // ==================== Token Generation (UserDetails-based) ====================

    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtConfig.getAccessTokenExpiration() * 1000L);
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, jwtConfig.getRefreshTokenExpiration() * 1000L);
    }

    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expiration) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(jwtConfig.getSecretKey(), Jwts.SIG.HS256)
                .compact();
    }

    // ==================== Token Validation ====================

    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaims(token);
            return claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    // ==================== Claims Extraction ====================

    public Long getUserIdFromToken(String token) {
        Claims claims = getClaims(token);
        String subject = claims.getSubject();
        return Long.valueOf(subject);
    }

    public String getEmailFromToken(String token) {
        Claims claims = getClaims(token);
        return claims.get("email", String.class);
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Role getRoleFromToken(String token) {
        Claims claims = getClaims(token);
        String roleStr = claims.get("role", String.class);
        if (roleStr == null) {
            return Role.USER;
        }
        return Role.valueOf(roleStr);
    }

    public String getNameFromToken(String token) {
        Claims claims = getClaims(token);
        return claims.get("name", String.class);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(jwtConfig.getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }


    // ==================== JWT Object Methods (Lesson 68 Refactoring) ====================

    public JWT parseToken(String token) {
        try {
            Claims claims = getClaims(token);
            return new JWT(claims, jwtConfig.getSecretKey());
        } catch (Exception e) {
            return null;
        }
    }

    public JWT generateAccessTokenJwt(User user) {
        Claims claims = buildClaims(user, jwtConfig.getAccessTokenExpiration());
        return new JWT(claims, jwtConfig.getSecretKey());
    }

    public JWT generateRefreshTokenJwt(User user) {
        Claims claims = buildClaims(user, jwtConfig.getRefreshTokenExpiration());
        return new JWT(claims, jwtConfig.getSecretKey());
    }

    private Claims buildClaims(User user, int expirationSeconds) {
        long nowMillis = System.currentTimeMillis();
        long expirationMillis = nowMillis + (expirationSeconds * 1000L);

        return Jwts.claims()
                .subject(String.valueOf(user.getId()))
                .add("email", user.getEmail())
                .add("name", user.getFullName())
                .add("role", user.getRole().name())
                .issuedAt(new Date(nowMillis))
                .expiration(new Date(expirationMillis))
                .build();
    }

    // ==================== Configuration Access ====================

    public int getAccessTokenExpiration() {
        return jwtConfig.getAccessTokenExpiration();
    }

    public int getRefreshTokenExpiration() {
        return jwtConfig.getRefreshTokenExpiration();
    }

    public long getExpirationTime() {
        return jwtConfig.getAccessTokenExpiration() * 1000L;
    }
}
