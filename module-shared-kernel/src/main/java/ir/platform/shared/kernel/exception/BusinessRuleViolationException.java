package ir.platform.shared.kernel.exception;

import org.springframework.http.HttpStatus;

public class BusinessRuleViolationException extends DomainException {

    private static final String DEFAULT_ERROR_CODE = "BUSINESS_RULE_VIOLATION";

    public BusinessRuleViolationException(String message) {
        super(message, DEFAULT_ERROR_CODE);
    }

    public BusinessRuleViolationException(String message, String errorCode) {
        super(message, errorCode);
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.UNPROCESSABLE_ENTITY;
    }
}
