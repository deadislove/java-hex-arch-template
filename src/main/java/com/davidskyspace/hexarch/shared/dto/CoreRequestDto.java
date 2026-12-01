package com.davidskyspace.hexarch.shared.dto;

import java.util.Map;

/**
 * Generic request envelope, equivalent to the NestJS template's
 * {@code shared/dto/core-request.dto.ts} ({@code CoreRequest<T>}): a {@code payload}
 * plus an open {@code meta} bag (request id, client IP, ...) for future cross-cutting
 * request metadata.
 *
 * <p>The User/Product example endpoints in this template bind their request DTOs
 * directly (the more common Spring idiom for {@code @RequestBody}) rather than wrapping
 * every body in this envelope, but the type is kept here — matching the spec's package
 * layout — for teams that want the NestJS template's explicit payload/meta envelope on
 * a given endpoint.
 *
 * @param payload the actual request body
 * @param meta    optional request metadata, {@code null} if not supplied
 */
public record CoreRequestDto<T>(T payload, Map<String, Object> meta) {

    public CoreRequestDto(T payload) {
        this(payload, null);
    }
}
