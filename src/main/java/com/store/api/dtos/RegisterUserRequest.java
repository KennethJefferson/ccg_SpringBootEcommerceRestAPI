package com.store.api.dtos;

import com.store.api.validation.Lowercase;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user registration requests.
 *
 * As demonstrated in lesson 25 - Creating Resources:
 * We need a separate DTO for creating users because:
 * - It includes the password field (which UserDto doesn't have)
 * - It doesn't include the ID field (database generates it)
 *
 * This better aligns with the request/response model of HTTP.
 * Using @Data annotation (combination of @Getter, @Setter, @ToString, @EqualsAndHashCode)
 * makes the code cleaner.
 *
 * Validation annotations applied as shown in lesson 31 (Jakarta Validation):
 * - @NotBlank ensures fields are not empty/whitespace
 * - @Size restricts string length
 * - @Email validates email format
 * - @Lowercase custom validation from lesson 34
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterUserRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Lowercase(message = "Email must be in lower case")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 25, message = "Password must be between 6 to 25 characters long")
    private String password;
}
