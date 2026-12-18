package ir.platform.shared.kernel.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class PhoneNumberValidator implements ConstraintValidator<ValidPhoneNumber, String> {

    private static final Pattern IRAN_MOBILE_PATTERN = Pattern.compile("^(\\+98|0)9\\d{9}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return IRAN_MOBILE_PATTERN.matcher(value).matches();
    }
}
