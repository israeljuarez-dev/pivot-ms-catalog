package com.proyecto_final.ms_catalog.infrastructure.adapter.in.rest.dto.response;

import java.time.Instant;
import java.util.List;
import lombok.Builder;

@Builder
public record ErrorResponseDto(
        Instant timestamp,
        int status,
        String error,
        String message,
        List<String> details) {
}
