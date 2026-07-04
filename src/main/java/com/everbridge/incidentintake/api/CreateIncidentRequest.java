package com.everbridge.incidentintake.api;

import com.everbridge.incidentintake.domain.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateIncidentRequest(
        @NotBlank String title,
        String description,
        @NotNull Severity severity,
        @NotBlank String reportedBy,
        String externalReferenceId
) {
}
