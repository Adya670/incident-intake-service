package com.everbridge.incidentintake.service;

import com.everbridge.incidentintake.api.CreateIncidentRequest;
import com.everbridge.incidentintake.domain.Incident;
import com.everbridge.incidentintake.repository.IncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    @Transactional
    public CreateIncidentResult createIncident(CreateIncidentRequest request) {
        Optional<String> externalReferenceId = Optional.ofNullable(request.externalReferenceId())
                .map(String::trim)
                .filter(referenceId -> !referenceId.isEmpty());

        if (externalReferenceId.isPresent()) {
            Optional<Incident> existingIncident = incidentRepository.findByExternalReferenceId(externalReferenceId.get());
            if (existingIncident.isPresent()) {
                return new CreateIncidentResult(existingIncident.get(), false);
            }
        }

        Incident incident = new Incident(
                request.title(),
                request.description(),
                request.severity(),
                request.reportedBy(),
                externalReferenceId.orElse(null)
        );
        return new CreateIncidentResult(incidentRepository.save(incident), true);
    }
}
