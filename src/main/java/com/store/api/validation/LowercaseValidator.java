package com.store.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator implementation for the {@link Lowercase} annotation.
 *
 * As demonstrated in lesson 34 - Custom Validation:
 * The validation logic is separate from the annotation declaration.
 * This class implements ConstraintValidator interface with two generic
 * type parameters:
 * 1. The annotation type (Lowercase)
 * 2. The type of data to validate (String)
 *
 * The isValid method contains the actual validation logic.
 */
public class LowercaseValidator implements ConstraintValidator<Lowercase, String> {

    /**
     * Initializes the validator.
     * Called before the first isValid call.
     *
     * @param constraintAnnotation the annotation instance
     */
    @Override
    public void initialize(Lowercase constraintAnnotation) {
        // No initialization needed for this simple validator
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    /**
     * Validates that the given string is lowercase.
     *
     * As shown in lesson 34:
     * - null values return true (nullable strings are allowed)
     * - lowercase check is done by comparing with lowercase version
     *
     * @param value the string value to validate
     * @param context the validation context
     * @return true if value is null or lowercase, false otherwise
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null values are considered valid (use @NotBlank/@NotNull for null checks)
        if (value == null) {
            return true;
        }

        // Check if the string equals its lowercase version
        return value.equals(value.toLowerCase());
    }
}
