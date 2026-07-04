package com.everbridge.incidentintake.repository;

import com.everbridge.incidentintake.domain.Incident;
import com.everbridge.incidentintake.domain.IncidentStatus;
import com.everbridge.incidentintake.domain.Severity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidentRepository extends JpaRepository<Incident, UUID> {

    Optional<Incident> findByExternalReferenceId(String externalReferenceId);

    List<Incident> findBySeverity(Severity severity);

    List<Incident> findByStatus(IncidentStatus status);

    List<Incident> findAllByOrderByCreatedAtAsc();

    List<Incident> findBySeverityOrderByCreatedAtAsc(Severity severity);
}
