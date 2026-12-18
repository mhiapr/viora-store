package ir.platform.shared.kernel.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.Set;

public class CurrencyCodeValidator implements ConstraintValidator<ValidCurrencyCode, String> {

    private Set<String> allowedCodes;

    @Override
    public void initialize(ValidCurrencyCode annotation) {
        this.allowedCodes = Set.copyOf(Arrays.asList(annotation.allowed()));
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return allowedCodes.contains(value);
    }
}
