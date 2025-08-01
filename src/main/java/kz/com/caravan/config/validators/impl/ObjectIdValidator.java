package kz.com.caravan.config.validators.impl;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import kz.com.caravan.config.validators.ValidObjectId;

public class ObjectIdValidator implements ConstraintValidator<ValidObjectId, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || !value.matches("^[a-fA-F0-9]{24}$")) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Invalid ObjectId format: must be 24 hex characters")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}

