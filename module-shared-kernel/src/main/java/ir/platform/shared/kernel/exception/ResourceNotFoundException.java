package ir.platform.shared.kernel.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends DomainException {

    private static final String DEFAULT_ERROR_CODE = "RESOURCE_NOT_FOUND";

    public ResourceNotFoundException(String message) {
        super(message, DEFAULT_ERROR_CODE);
    }

    public ResourceNotFoundException(String message, String errorCode) {
        super(message, errorCode);
    }

    @Override
    public HttpStatus getHttpStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
