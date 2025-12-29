package com.store.api.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for changing a user's password.
 *
 * As shown in lesson 28 - password updates represent an ACTION rather than
 * just modifying a field. For security reasons, we require both the old
 * password (for verification) and the new password.
 *
 * This is handled via POST request to /users/{id}/change-password
 * because we're creating a "change password request" action.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequest {

    @NotBlank(message = "Old password is required")
    private String oldPassword;

    @NotBlank(message = "New password is required")
    @Size(min = 6, max = 25, message = "Password must be between 6 to 25 characters long")
    private String newPassword;
}
