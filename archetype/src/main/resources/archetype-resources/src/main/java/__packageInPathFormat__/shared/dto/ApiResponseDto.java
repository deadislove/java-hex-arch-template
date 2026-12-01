package ${package}.shared.dto;

import java.time.Instant;
import java.util.List;

/**
 * Uniform HTTP envelope every controller response is wrapped in, equivalent to the
 * NestJS template's {@code shared/dto/api-resposne.dto.ts} + {@code ResponseUtil}.
 * Success wrapping happens centrally in
 * {@link ${package}.shared.interceptor.ResponseWrappingAdvice}; failure
 * wrapping happens in {@link ${package}.shared.exception.GlobalExceptionHandler}.
 * Controllers never construct this type directly.
 *
 * @param success whether the request succeeded
 * @param data    the payload on success, {@code null} on failure
 * @param errors  the list of error messages on failure, {@code null} on success
 * @param timestamp when the response was produced
 */
public record ApiResponseDto<T>(boolean success, T data, List<String> errors, Instant timestamp) {

    public static <T> ApiResponseDto<T> success(T data) {
        return new ApiResponseDto<>(true, data, null, Instant.now());
    }

    public static <T> ApiResponseDto<T> fail(List<String> errors) {
        return new ApiResponseDto<>(false, null, errors, Instant.now());
    }
}
