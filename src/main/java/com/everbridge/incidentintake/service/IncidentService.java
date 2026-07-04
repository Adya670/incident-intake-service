package com.everbridge.incidentintake.service;

import com.everbridge.incidentintake.api.CreateIncidentRequest;
import com.everbridge.incidentintake.api.UpdateIncidentStatusRequest;
import com.everbridge.incidentintake.domain.Incident;
import com.everbridge.incidentintake.domain.IncidentEvent;
import com.everbridge.incidentintake.domain.IncidentEventType;
import com.everbridge.incidentintake.domain.IncidentStatus;
import com.everbridge.incidentintake.domain.Severity;
import com.everbridge.incidentintake.repository.IncidentEventRepository;
import com.everbridge.incidentintake.repository.IncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentEventRepository incidentEventRepository;

    public IncidentService(IncidentRepository incidentRepository, IncidentEventRepository incidentEventRepository) {
        this.incidentRepository = incidentRepository;
        this.incidentEventRepository = incidentEventRepository;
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
        Incident savedIncident = incidentRepository.save(incident);
        incidentEventRepository.save(new IncidentEvent(
                savedIncident,
                IncidentEventType.CREATED,
                null,
                savedIncident.getStatus(),
                savedIncident.getReportedBy(),
                "Incident reported"
        ));
        return new CreateIncidentResult(savedIncident, true);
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

    @Transactional
    public Incident updateIncidentStatus(UUID incidentId, UpdateIncidentStatusRequest request) {
        Incident incident = getIncident(incidentId);
        IncidentStatus previousStatus = incident.getStatus();

        incident.updateStatus(request.status());
        Incident savedIncident = incidentRepository.save(incident);

        incidentEventRepository.save(new IncidentEvent(
                savedIncident,
                IncidentEventType.STATUS_CHANGED,
                previousStatus,
                savedIncident.getStatus(),
                request.actor(),
                request.message()
        ));

        return savedIncident;
    }

    @Transactional(readOnly = true)
    public List<IncidentEvent> getIncidentEvents(UUID incidentId) {
        if (!incidentRepository.existsById(incidentId)) {
            throw new IncidentNotFoundException(incidentId);
        }
        return incidentEventRepository.findByIncidentIdOrderByCreatedAtAsc(incidentId);
    }
}
