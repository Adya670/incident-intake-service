package com.everbridge.incidentintake.service;

import com.everbridge.incidentintake.api.CreateIncidentRequest;
import com.everbridge.incidentintake.domain.Incident;
import com.everbridge.incidentintake.domain.Severity;
import com.everbridge.incidentintake.repository.IncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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

    @Transactional(readOnly = true)
    public Incident getIncident(UUID incidentId) {
        return incidentRepository.findById(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(incidentId));
    }

    @Transactional(readOnly = true)
    public List<Incident> listIncidents(Severity severity) {
        if (severity == null) {
            return incidentRepository.findAllByOrderByCreatedAtAsc();
        }
        return incidentRepository.findBySeverityOrderByCreatedAtAsc(severity);
    }
}
