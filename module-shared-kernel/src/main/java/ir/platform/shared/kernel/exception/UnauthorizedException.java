package ir.platform.shared.kernel.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends DomainException {

    private static final String DEFAULT_ERROR_CODE = "UNAUTHORIZED";

    public UnauthorizedException(String message) {
        super(message, DEFAULT_ERROR_CODE);
    }

    public UnauthorizedException(String message, String errorCode) {
        super(message, errorCode);
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.UNAUTHORIZED;
    }
}
