package com.everbridge.incidentintake.repository;

import com.everbridge.incidentintake.domain.Incident;
import com.everbridge.incidentintake.domain.IncidentStatus;
import com.everbridge.incidentintake.domain.Severity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class IncidentRepositoryTests {

    @Autowired
    private IncidentRepository incidentRepository;

    @Test
    void persistsAndReloadsIncidentWithDefaultsAndTimestamps() {
        Incident saved = incidentRepository.save(new Incident(
                "Facility power outage",
                "Backup generator failed during storm response",
                Severity.HIGH,
                "ops-dispatch",
                null
        ));

        Incident reloaded = incidentRepository.findById(saved.getId()).orElseThrow();

        assertThat(reloaded.getId()).isNotNull();
        assertThat(reloaded.getTitle()).isEqualTo("Facility power outage");
        assertThat(reloaded.getDescription()).isEqualTo("Backup generator failed during storm response");
        assertThat(reloaded.getSeverity()).isEqualTo(Severity.HIGH);
        assertThat(reloaded.getStatus()).isEqualTo(IncidentStatus.REPORTED);
        assertThat(reloaded.getReportedBy()).isEqualTo("ops-dispatch");
        assertThat(reloaded.getCreatedAt()).isNotNull();
        assertThat(reloaded.getUpdatedAt()).isNotNull();
    }

    @Test
    void findsIncidentByExternalReferenceId() {
        Incident saved = incidentRepository.save(new Incident(
                "Security alarm",
                null,
                Severity.MEDIUM,
                "security-console",
                "alarm-4242"
        ));

        assertThat(incidentRepository.findByExternalReferenceId("alarm-4242"))
                .hasValueSatisfying(incident -> assertThat(incident.getId()).isEqualTo(saved.getId()));
    }
}
