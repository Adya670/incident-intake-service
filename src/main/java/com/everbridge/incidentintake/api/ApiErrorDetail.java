package com.everbridge.incidentintake.api;

public record ApiErrorDetail(
        String field,
        String message
) {
}
