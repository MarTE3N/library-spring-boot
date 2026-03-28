package pl.hekkert.library.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends BackendException {
    private static final HttpStatus httpStatusCode = HttpStatus.NOT_FOUND;

    public NotFoundException(String detailMessage) {
        super(detailMessage, httpStatusCode);
    }
    public NotFoundException(String message, String detailMessage) {
        super(message, detailMessage, httpStatusCode);
    }
}

