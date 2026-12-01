package com.davidskyspace.hexarch.shared.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

/**
 * Carries a failed {@link com.davidskyspace.hexarch.shared.core.Result}'s errors plus
 * the HTTP status they should surface as, thrown by
 * {@link com.davidskyspace.hexarch.shared.core.ResultHelper} and caught by
 * {@link GlobalExceptionHandler}. Equivalent to the NestJS template raising an
 * {@code HttpException} with a given {@code HttpStatus} from {@code handleResult}'s
 * {@code handleFailure} branch.
 */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final List<String> errors;

    public BusinessException(HttpStatus status, List<String> errors) {
        super(String.join(", ", errors));
        this.status = status;
        this.errors = errors;
    }

    public BusinessException(HttpStatus status, String error) {
        this(status, List.of(error));
    }

    public HttpStatus getStatus() {
        return status;
    }

    public List<String> getErrors() {
        return errors;
    }
}
