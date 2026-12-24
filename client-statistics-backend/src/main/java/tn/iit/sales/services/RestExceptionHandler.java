package tn.iit.sales.services;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.iit.sales.metier.ClientNotFoundException;

/** Turns the Java exceptions into clear JSON responses. */
@RestControllerAdvice
public class RestExceptionHandler {

    // The client does not exist: 404
    @ExceptionHandler(ClientNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleClientNotFound(ClientNotFoundException e) {
        return new ErrorResponse(404, "Not Found", e.getMessage());
    }

    // A parameter has the wrong type, for example ?status=ABC or ?limit=ABC: 400
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleWrongType(MethodArgumentTypeMismatchException e) {
        return new ErrorResponse(400, "Bad Request", "Invalid value for parameter: " + e.getName());
    }

    // The metier refused a value, for example ?limit=0: 400
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleIllegalArgument(IllegalArgumentException e) {
        return new ErrorResponse(400, "Bad Request", e.getMessage());
    }
}
