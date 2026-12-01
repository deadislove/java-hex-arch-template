package com.davidskyspace.hexarch.shared.core;

import java.util.function.Function;

import org.springframework.http.HttpStatus;

import com.davidskyspace.hexarch.shared.exception.BusinessException;

/**
 * Static helper that converts a {@link Result} into a response DTO, or throws a
 * {@link BusinessException} on failure for {@code GlobalExceptionHandler} to translate
 * into the uniform error envelope. Equivalent to the NestJS template's
 * {@code shared/core/result-helper.ts} ({@code handleResult} / {@code handleResultWithoutMapping}),
 * replacing {@code ResultAsync} since Spring MVC's default blocking model needs no
 * promise-chaining helper (spec section 3.3).
 */
public final class ResultHelper {

    private ResultHelper() {
    }

    public static <T, R> R handle(Result<T> result, Function<T, R> mapper) {
        return handle(result, mapper, HttpStatus.BAD_REQUEST);
    }

    public static <T, R> R handle(Result<T> result, Function<T, R> mapper, HttpStatus errorStatus) {
        if (result.isFailure()) {
            throw new BusinessException(errorStatus, result.getErrors());
        }
        return mapper.apply(result.getValue());
    }

    public static <T> T handleWithoutMapping(Result<T> result) {
        return handle(result, Function.identity());
    }

    public static <T> T handleWithoutMapping(Result<T> result, HttpStatus errorStatus) {
        return handle(result, Function.identity(), errorStatus);
    }
}
