package com.davidskyspace.hexarch.shared.interceptor;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.davidskyspace.hexarch.shared.dto.ApiResponseDto;

/**
 * Wraps every successful controller response body in {@link ApiResponseDto}, equivalent
 * to the NestJS template's {@code shared/interceptors/response.interceptor.ts}
 * ({@code ResponseInterceptor}). Failure responses are shaped separately by
 * {@link com.davidskyspace.hexarch.shared.exception.GlobalExceptionHandler}, since a
 * thrown exception never reaches {@code beforeBodyWrite}.
 */
@RestControllerAdvice
public class ResponseWrappingAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request,
            ServerHttpResponse response) {

        if (body instanceof ApiResponseDto<?>) {
            return body;
        }
        return ApiResponseDto.success(body);
    }
}
