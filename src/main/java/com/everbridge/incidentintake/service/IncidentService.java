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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class IncidentService {

    private static final Logger log = LoggerFactory.getLogger(IncidentService.class);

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
                log.info(
                        "event=incident_duplicate_external_reference incidentId={} externalReferenceId={} status={}",
                        existingIncident.get().getId(),
                        externalReferenceId.get(),
                        existingIncident.get().getStatus()
                );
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
        log.info(
                "event=incident_created incidentId={} severity={} status={} reportedBy={} externalReferenceId={}",
                savedIncident.getId(),
                savedIncident.getSeverity(),
                savedIncident.getStatus(),
                savedIncident.getReportedBy(),
                savedIncident.getExternalReferenceId()
        );
        return new CreateIncidentResult(savedIncident, true);
    }

    @Transactional(readOnly = true)
    public Incident getIncident(UUID incidentId) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(incidentId));
        log.info(
                "event=incident_retrieved incidentId={} severity={} status={}",
                incident.getId(),
                incident.getSeverity(),
                incident.getStatus()
        );
        return incident;
    }

    @Transactional(readOnly = true)
    public List<Incident> listIncidents(Severity severity) {
        List<Incident> incidents;
        if (severity == null) {
            incidents = incidentRepository.findAllByOrderByCreatedAtAsc();
        } else {
            incidents = incidentRepository.findBySeverityOrderByCreatedAtAsc(severity);
        }
        log.info(
                "event=incident_listed severityFilter={} resultCount={}",
                severity,
                incidents.size()
        );
        return incidents;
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
        log.info(
                "event=incident_status_changed incidentId={} fromStatus={} toStatus={} actor={}",
                savedIncident.getId(),
                previousStatus,
                savedIncident.getStatus(),
                request.actor()
        );

        return savedIncident;
    }

    @Transactional(readOnly = true)
    public List<IncidentEvent> getIncidentEvents(UUID incidentId) {
        if (!incidentRepository.existsById(incidentId)) {
            throw new IncidentNotFoundException(incidentId);
        }
        List<IncidentEvent> events = incidentEventRepository.findByIncidentIdOrderByCreatedAtAsc(incidentId);
        log.info(
                "event=incident_history_retrieved incidentId={} eventCount={}",
                incidentId,
                events.size()
        );
        return events;
    }
}
