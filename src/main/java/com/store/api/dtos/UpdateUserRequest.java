package com.store.api.dtos;

import com.store.api.validation.Lowercase;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating user account information.
 *
 * As demonstrated in lesson 26 - Updating Resources:
 * We create a separate DTO for updates because the fields needed may
 * differ from registration or display. This keeps concerns separated
 * and allows independent evolution.
 *
 * Note: Password updates are handled separately for security reasons
 * (requiring old password + new password verification) as shown in lesson 28.
 *
 * Validation annotations applied as shown in lessons 31-34:
 * - @NotBlank ensures fields are not empty/whitespace
 * - @Size restricts string length
 * - @Email validates email format
 * - @Lowercase custom validation for email (lesson 34)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Lowercase(message = "Email must be in lower case")
    private String email;
}
