package com.store.api.config;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;

/**
 * JwtConfig - Configuration class for JWT settings.
 *
 * As explained in lesson 64 (Externalizing JWT Configuration):
 * "Currently we have hard coded the token expression in multiple places.
 * That's not ideal, because if you ever want to change it you would have
 * to update it in more than one spot. A better approach is to move this
 * value into our application configuration so we can manage it from a single place."
 *
 * This class encapsulates all JWT-related configuration:
 * - secret: The signing key for tokens
 * - accessTokenExpiration: How long access tokens are valid (seconds)
 * - refreshTokenExpiration: How long refresh tokens are valid (seconds)
 *
 * Configuration is read from application.yaml under spring.jwt prefix:
 * spring:
 *   jwt:
 *     secret: your-256-bit-secret-key
 *     access-token-expiration: 300     # 5 minutes
 *     refresh-token-expiration: 604800 # 7 days
 *
 * As shown in the transcript:
 * "We can create a new class for encapsulating all the token settings.
 * We annotate this with @Configuration, @ConfigurationProperties and @Data
 * and declare all our settings."
 */
@Configuration
@ConfigurationProperties(prefix = "spring.jwt")
@Data
public class JwtConfig {

    /**
     * The secret key for signing JWT tokens.
     * Must be at least 256 bits (32 characters) for HS256.
     *
     * IMPORTANT: This should be stored securely (e.g., environment variable)
     * and never committed to version control.
     */
    private String secret;

    /**
     * Access token expiration time in seconds.
     * Default: 300 seconds (5 minutes)
     *
     * As explained in the transcript:
     * "Our access token should be short lived, typically 15 minutes or less.
     * In this application, let's expire our access tokens after 5 minutes."
     */
    private int accessTokenExpiration = 300;

    /**
     * Refresh token expiration time in seconds.
     * Default: 604800 seconds (7 days)
     *
     * As explained in lesson 62:
     * "The refresh token is used to get a new access token when the current one expires.
     * It's just another JSON web token, but it's long lived, usually valid for 7 days or more."
     */
    private int refreshTokenExpiration = 604800;

    /**
     * Get the secret key for JWT signing/verification.
     *
     * Decodes the Base64-encoded secret and creates an HMAC key.
     * The key must be at least 256 bits for HS256 algorithm.
     *
     * As explained in the transcript:
     * "We can extract this and put it into our jwt config class.
     * So, here we define a new method that returns a secret key."
     *
     * @return The secret key for signing/verifying tokens
     */
    public SecretKey getSecretKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
