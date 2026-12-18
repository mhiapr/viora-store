package ir.platform.shared.kernel.exception;

import org.springframework.http.HttpStatus;

public class ConflictException extends DomainException {

    private static final String DEFAULT_ERROR_CODE = "CONFLICT";

    public ConflictException(String message) {
        super(message, DEFAULT_ERROR_CODE);
    }

    public ConflictException(String message, String errorCode) {
        super(message, errorCode);
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.CONFLICT;
    }
}
