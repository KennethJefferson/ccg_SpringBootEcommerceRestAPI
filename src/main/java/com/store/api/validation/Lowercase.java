package com.store.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom validation annotation to ensure a string is lowercase.
 *
 * As demonstrated in lesson 34 - Custom Validation Annotations:
 * Built-in validation annotations like @NotBlank and @Size help enforce
 * basic rules, but sometimes we need more control. This annotation
 * enforces that a string value is lowercase.
 *
 * Usage:
 * <pre>
 * {@code
 * @Lowercase(message = "Email must be in lower case")
 * private String email;
 * }
 * </pre>
 *
 * The validation logic is implemented in {@link LowercaseValidator}.
 */
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = LowercaseValidator.class)
public @interface Lowercase {

    /**
     * Default error message when validation fails.
     *
     * @return the error message
     */
    String message() default "must be lowercase";

    /**
     * Validation groups for grouping constraints.
     *
     * @return the groups
     */
    Class<?>[] groups() default {};

    /**
     * Payload for clients to associate metadata with constraints.
     *
     * @return the payload
     */
    Class<? extends Payload>[] payload() default {};
}
