package ir.platform.bootstrap.exception;

import ir.platform.shared.kernel.exception.ConflictException;
import ir.platform.shared.kernel.exception.DomainException;
import ir.platform.shared.kernel.exception.PersianErrorMessages;
import ir.platform.shared.kernel.exception.ProblemDetailFactory;
import ir.platform.shared.kernel.i18n.Messages;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomainException(DomainException exception) {
        log.warn("Domain exception handled: errorCode={}, message={}",
                exception.getErrorCode(), exception.getMessage());
        return ProblemDetailFactory.fromDomainException(exception);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(MethodArgumentNotValidException exception) {
        Map<String, String> violations = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            violations.put(fieldError.getField(),
                    PersianErrorMessages.resolveValidation(fieldError.getField(), fieldError.getDefaultMessage()));
        }

        log.warn("Validation failed: violations={}", violations);

        ProblemDetail problemDetail = ProblemDetailFactory.fromStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                Messages.get("exception.validation.failed"),
                "VALIDATION_FAILED");
        problemDetail.setProperty("violations", violations);
        return problemDetail;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException exception) {
        log.warn("Constraint violation: {}", exception.getMessage());
        return ProblemDetailFactory.fromStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                Messages.get("exception.validation.failed"),
                "VALIDATION_FAILED");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParameter(MissingServletRequestParameterException exception) {
        log.warn("Missing request parameter: {}", exception.getParameterName());
        return ProblemDetailFactory.fromStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                Messages.get("exception.missingParameter", exception.getParameterName()),
                "VALIDATION_FAILED");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        log.warn("Type mismatch for parameter: {}", exception.getName());
        return ProblemDetailFactory.fromStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                Messages.get("exception.typeMismatch", exception.getName()),
                "VALIDATION_FAILED");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException exception) {
        log.warn("Unreadable request body: {}", exception.getMessage());
        return ProblemDetailFactory.fromStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                Messages.get("exception.unreadableBody"),
                "VALIDATION_FAILED");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException exception) {
        log.warn("Data integrity violation: {}", exception.getMessage());
        return ProblemDetailFactory.fromStatusAndDetail(
                HttpStatus.CONFLICT,
                Messages.get("exception.dataIntegrity"),
                "CONFLICT");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleMaxUpload(MaxUploadSizeExceededException exception) {
        log.warn("Upload size exceeded: {}", exception.getMessage());
        return ProblemDetailFactory.fromStatusAndDetail(
                HttpStatus.PAYLOAD_TOO_LARGE,
                Messages.get("exception.maxUpload"),
                "VALIDATION_FAILED");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail handleMethodNotSupported(HttpRequestMethodNotSupportedException exception) {
        log.warn("Method not supported: {}", exception.getMethod());
        return ProblemDetailFactory.fromStatusAndDetail(
                HttpStatus.METHOD_NOT_ALLOWED,
                Messages.get("exception.methodNotSupported"),
                "METHOD_NOT_ALLOWED");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail handleNoResourceFound(NoResourceFoundException exception) {
        log.warn("Resource not found: {}", exception.getResourcePath());
        return ProblemDetailFactory.fromStatusAndDetail(
                HttpStatus.NOT_FOUND,
                Messages.get("exception.resourceNotFound"),
                "RESOURCE_NOT_FOUND");
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLockingException(ObjectOptimisticLockingFailureException exception) {
        log.warn("Optimistic locking conflict: {}", exception.getMessage());

        ConflictException conflictException = new ConflictException(
                Messages.get("exception.optimisticLock"),
                "OPTIMISTIC_LOCK_CONFLICT");
        return ProblemDetailFactory.fromDomainException(conflictException);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception exception) {
        log.error("Unexpected error occurred", exception);

        return ProblemDetailFactory.fromStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                Messages.get("exception.unexpected"),
                "INTERNAL_SERVER_ERROR");
    }
}