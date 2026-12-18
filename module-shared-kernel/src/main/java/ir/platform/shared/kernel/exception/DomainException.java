package ir.platform.shared.kernel.exception;

import org.springframework.http.HttpStatus;

public abstract class DomainException extends RuntimeException {

    private final String errorCode;

    protected DomainException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public abstract HttpStatus getHttpStatus();
}
