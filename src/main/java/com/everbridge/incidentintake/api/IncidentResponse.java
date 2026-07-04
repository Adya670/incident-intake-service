package com.everbridge.incidentintake.api;

import com.everbridge.incidentintake.domain.Incident;
import com.everbridge.incidentintake.domain.IncidentStatus;
import com.everbridge.incidentintake.domain.Severity;

import java.time.Instant;
import java.util.UUID;

public record IncidentResponse(
        UUID id,
        String title,
        String description,
        Severity severity,
        IncidentStatus status,
        String reportedBy,
        String externalReferenceId,
        Instant createdAt,
        Instant updatedAt
) {
    public static IncidentResponse from(Incident incident) {
        return new IncidentResponse(
                incident.getId(),
                incident.getTitle(),
                incident.getDescription(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getReportedBy(),
                incident.getExternalReferenceId(),
                incident.getCreatedAt(),
                incident.getUpdatedAt()
        );
    }
}
