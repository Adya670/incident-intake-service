package com.everbridge.incidentintake.api;

import com.everbridge.incidentintake.domain.IncidentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateIncidentStatusRequest(
        @NotNull IncidentStatus status,
        @NotBlank String actor,
        String message
) {
}
