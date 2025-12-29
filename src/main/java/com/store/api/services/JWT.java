package com.store.api.services;

import com.store.api.entities.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.Getter;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT - A wrapper class encapsulating JWT token behavior.
 *
 * As explained in lesson 68 (Exercise - Refactoring the JwtService):
 * "Right now our JWT service class works well, but if you take a closer look,
 * you'll realize that we're treating this class like a bag of utility functions.
 * So here we have functions like getRoleFromToken, getUserIDFromToken, getClaims,
 * validateToken, all these methods take a token as a string and return a result.
 * This is what we call a procedural or service oriented approach."
 *
 * "I want you to create a new class called JWT that encapsulates token related behavior.
 * In this class we should have two private fields, claims and key.
 * Now in this class we should expose all the token related behavior or logic.
 * We'll have methods like isValid, getUserID, getRole and toString."
 *
 * This class follows the Information Expert principle:
 * "This object encapsulates all the data about a JSON web token.
 * So any logic or any behavior related to this data should be encapsulated by this class.
 * It shouldn't be somewhere else like in a service."
 */
@Getter
public class JWT {

    private final Claims claims;
    private final SecretKey secretKey;

    /**
     * Create a new JWT wrapper.
     *
     * @param claims    The JWT claims
     * @param secretKey The secret key for signing
     */
    public JWT(Claims claims, SecretKey secretKey) {
        this.claims = claims;
        this.secretKey = secretKey;
    }

    /**
     * Check if the token is expired.
     *
     * As explained in lesson 68:
     * "What does isValid mean? We can't tell unless we look at the implementation.
     * So in this context, a token is valid if it's not expired.
     * So how about we rename this method to isExpired."
     *
     * @return true if the token has expired
     */
    public boolean isExpired() {
        return claims.getExpiration().before(new Date());
    }

    /**
     * Get the user ID from the token subject.
     *
     * As explained in lesson 68:
     * "We go to our claims, get the subject and convert it to a long."
     *
     * @return The user ID
     */
    public Long getUserId() {
        return Long.parseLong(claims.getSubject());
    }

    /**
     * Get the user's role from the token claims.
     *
     * As explained in lesson 68:
     * "We get the claims, get the claim with the name of role.
     * We read the value as a string and parse it into a role object."
     *
     * @return The user's role
     */
    public Role getRole() {
        String roleStr = claims.get("role", String.class);
        if (roleStr == null) {
            return Role.USER; // Default to USER if not present
        }
        return Role.valueOf(roleStr);
    }

    /**
     * Get the user's email from the token claims.
     *
     * @return The user's email
     */
    public String getEmail() {
        return claims.get("email", String.class);
    }

    /**
     * Get the user's name from the token claims.
     *
     * @return The user's name
     */
    public String getName() {
        return claims.get("name", String.class);
    }

    /**
     * Get the token expiration date.
     *
     * @return The expiration date
     */
    public Date getExpiration() {
        return claims.getExpiration();
    }

    /**
     * Get the token issued at date.
     *
     * @return The issued at date
     */
    public Date getIssuedAt() {
        return claims.getIssuedAt();
    }

    /**
     * Convert the JWT to its string representation (compact form).
     *
     * As explained in lesson 68:
     * "Here we create a builder object. We're not going to add individual claims
     * because all these claims exist in our JWT class. So instead, we call claims
     * to pass all our claims in one go. And then we need to sign this with our
     * private key. Once we do that, then we can convert it to a string."
     *
     * @return The JWT as a compact string
     */
    @Override
    public String toString() {
        return Jwts.builder()
                .claims(claims)
                .signWith(secretKey)
                .compact();
    }
}
