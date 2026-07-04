package com.everbridge.incidentintake.service;

import com.everbridge.incidentintake.domain.Incident;

public record CreateIncidentResult(
        Incident incident,
        boolean created
) {
}
