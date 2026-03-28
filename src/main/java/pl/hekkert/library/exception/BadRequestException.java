package pl.hekkert.library.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends BackendException {
    private static final HttpStatus httpStatusCode = HttpStatus.BAD_REQUEST;

    public BadRequestException(String detailMessage) {
        super(detailMessage, httpStatusCode);
    }
    public BadRequestException(String message, String detailMessage) {
        super(message, detailMessage, httpStatusCode);
    }
}


