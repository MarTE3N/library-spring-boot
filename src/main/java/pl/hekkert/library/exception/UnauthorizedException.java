package pl.hekkert.library.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends BackendException {
    private static final HttpStatus httpStatusCode = HttpStatus.UNAUTHORIZED;

    public UnauthorizedException(String detailMessage) {
        super(detailMessage, httpStatusCode);
    }
    public UnauthorizedException(String message, String detailMessage) {
        super(message, detailMessage, httpStatusCode);
    }
}

