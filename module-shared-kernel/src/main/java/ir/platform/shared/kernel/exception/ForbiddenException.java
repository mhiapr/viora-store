package ir.platform.shared.kernel.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends DomainException {

    private static final String DEFAULT_ERROR_CODE = "FORBIDDEN";

    public ForbiddenException(String message) {
        super(message, DEFAULT_ERROR_CODE);
    }

    public ForbiddenException(String message, String errorCode) {
        super(message, errorCode);
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.FORBIDDEN;
    }
}
