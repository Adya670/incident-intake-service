package com.everbridge.incidentintake.service;

import com.everbridge.incidentintake.api.CreateIncidentRequest;
import com.everbridge.incidentintake.domain.Incident;
import com.everbridge.incidentintake.repository.IncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    @Transactional
    public Incident createIncident(CreateIncidentRequest request) {
        Incident incident = new Incident(
                request.title(),
                request.description(),
                request.severity(),
                request.reportedBy(),
                request.externalReferenceId()
        );
        return incidentRepository.save(incident);
    }
}
