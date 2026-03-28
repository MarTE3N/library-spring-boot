package pl.hekkert.library.exception;

import org.springframework.http.HttpStatus;

public class InternalServerErrorException extends BackendException {
    private static final HttpStatus httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR;

    public InternalServerErrorException(String detailMessage) {
        super(detailMessage, httpStatusCode);
    }
    public InternalServerErrorException(String message, String detailMessage) {
        super(message, detailMessage, httpStatusCode);
    }
}

