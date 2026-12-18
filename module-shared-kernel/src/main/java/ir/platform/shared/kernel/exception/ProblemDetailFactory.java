package ir.platform.shared.kernel.exception;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.time.OffsetDateTime;

public final class ProblemDetailFactory {

    private static final String TRACE_ID_MDC_KEY = "traceId";

    private ProblemDetailFactory() {
    }

    public static ProblemDetail fromDomainException(DomainException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                exception.getHttpStatus(),
                PersianErrorMessages.resolve(exception.getErrorCode(), exception.getMessage()));
        enrich(problemDetail, exception.getErrorCode());
        return problemDetail;
    }

    public static ProblemDetail fromStatusAndDetail(HttpStatus status, String detail, String errorCode) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                status,
                PersianErrorMessages.resolve(errorCode, detail));
        enrich(problemDetail, errorCode);
        return problemDetail;
    }

    private static void enrich(ProblemDetail problemDetail, String errorCode) {
        problemDetail.setProperty("errorCode", errorCode);
        problemDetail.setProperty("timestamp", OffsetDateTime.now().toString());

        String traceId = MDC.get(TRACE_ID_MDC_KEY);
        if (traceId != null) {
            problemDetail.setProperty("traceId", traceId);
        }
    }
}
