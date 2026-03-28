package pl.hekkert.library.advice;


import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import pl.hekkert.library.exception.BackendException;
import pl.hekkert.library.exception.BadRequestException;
import pl.hekkert.library.exception.InternalServerErrorException;
import pl.hekkert.library.exception.NotFoundException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.time.LocalDate;


@RestControllerAdvice
public class ErrorAdvice {

    private static final Logger log = LoggerFactory.getLogger(ErrorAdvice.class);


    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ErrorResponse handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        if (ex.getCause() instanceof InvalidFormatException ife) {
            if (ife.getTargetType().equals(LocalDate.class)) {
                return new BadRequestException("Invalid date format. Please use ISO format (yyyy-MM-dd).").toErrorResponse();
            }
        }
        return new BadRequestException("Invalid request format.").toErrorResponse();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ErrorResponse handleValidationExceptions(MethodArgumentNotValidException ex) {
        var fieldError = ex.getBindingResult().getFieldError();
        String defaultMessage = fieldError != null ? fieldError.getDefaultMessage() : null;
        return new BadRequestException(defaultMessage).toErrorResponse();
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoResourceFoundException.class)
    public ErrorResponse handleResourceNotFound(NoResourceFoundException ignoredEx) {
        return new NotFoundException("Endpoint not found: ").toErrorResponse();
    }

    @ExceptionHandler(BackendException.class)
    public ErrorResponse handleBackendException(BackendException ex, HttpServletResponse response) {
        return ex.toErrorResponse(response);
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ErrorResponse handleException(Exception ex) {
        log.error("An unexpected error occurred: {}", ex.getMessage(), ex);
        return new InternalServerErrorException("An unexpected error occurred. Please try again later.").toErrorResponse();
    }
}
