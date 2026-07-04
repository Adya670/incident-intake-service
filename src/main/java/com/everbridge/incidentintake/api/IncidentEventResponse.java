package com.everbridge.incidentintake.api;

import com.everbridge.incidentintake.domain.IncidentEvent;
import com.everbridge.incidentintake.domain.IncidentEventType;
import com.everbridge.incidentintake.domain.IncidentStatus;

import java.time.Instant;
import java.util.UUID;

public record IncidentEventResponse(
        UUID id,
        IncidentEventType eventType,
        IncidentStatus fromStatus,
        IncidentStatus toStatus,
        String actor,
        String message,
        Instant createdAt
) {
    public static IncidentEventResponse from(IncidentEvent event) {
        return new IncidentEventResponse(
                event.getId(),
                event.getEventType(),
                event.getFromStatus(),
                event.getToStatus(),
                event.getActor(),
                event.getMessage(),
                event.getCreatedAt()
        );
    }
}
