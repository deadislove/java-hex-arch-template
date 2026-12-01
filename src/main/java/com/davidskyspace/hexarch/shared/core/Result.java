package com.davidskyspace.hexarch.shared.core;

import java.util.List;

/**
 * Errors-as-values container, equivalent to the NestJS template's
 * {@code shared/core/result.ts}. Ports/adapters and application services return
 * {@code Result<T>} instead of throwing for expected business failures ("not found",
 * "validation failed", "conflict", ...); unchecked exceptions remain reserved for truly
 * unexpected technical failures that {@code GlobalExceptionHandler} catches.
 *
 * @param <T> the type of value a successful result carries
 */
public final class Result<T> {

    private final boolean success;
    private final List<String> errors;
    private final T value;

    private Result(boolean success, List<String> errors, T value) {
        if (success && errors != null && !errors.isEmpty()) {
            throw new IllegalStateException("Successful result can't have errors");
        }
        if (!success && (errors == null || errors.isEmpty())) {
            throw new IllegalStateException("Failed result must have errors");
        }
        this.success = success;
        this.errors = errors;
        this.value = value;
    }

    public static <U> Result<U> ok(U value) {
        return new Result<>(true, null, value);
    }

    public static <U> Result<U> fail(String error) {
        return new Result<>(false, List.of(error), null);
    }

    public static <U> Result<U> fail(List<String> errors) {
        return new Result<>(false, errors, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isFailure() {
        return !success;
    }

    public List<String> getErrors() {
        return errors;
    }

    public T getValue() {
        if (isFailure()) {
            throw new IllegalStateException("Can't get the value of a failed result. Errors: " + String.join(", ", errors));
        }
        return value;
    }
}
