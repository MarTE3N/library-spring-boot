package pl.hekkert.library.exception;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.ErrorResponse;

public class BackendException extends RuntimeException {
    private final String detailMessage;
    private final HttpStatusCode httpStatusCode;

    public BackendException(String message, String detailMessage, HttpStatusCode httpStatusCode) {
        this.detailMessage = detailMessage;
        this.httpStatusCode = httpStatusCode;
        super(message);
    }

    public BackendException(String detailMessage, HttpStatusCode httpStatusCode) {
        this.detailMessage = detailMessage;
        this.httpStatusCode = httpStatusCode;
        super("Http status code: " + httpStatusCode.value());
    }

    public ErrorResponse toErrorResponse() {
        return ErrorResponse.create(this, httpStatusCode, detailMessage);
    }
    public ErrorResponse toErrorResponse(HttpServletResponse response) {
        response.setStatus(httpStatusCode.value());
        return ErrorResponse.create(this, httpStatusCode, detailMessage);
    }
}
