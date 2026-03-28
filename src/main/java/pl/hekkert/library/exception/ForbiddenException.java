package pl.hekkert.library.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends BackendException {
    private static final HttpStatus httpStatusCode = HttpStatus.FORBIDDEN;

    public ForbiddenException(String detailMessage) {
        super(detailMessage, httpStatusCode);
    }
}

