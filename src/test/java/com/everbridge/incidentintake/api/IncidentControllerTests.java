package com.everbridge.incidentintake.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.everbridge.incidentintake.domain.Incident;
import com.everbridge.incidentintake.domain.IncidentEventType;
import com.everbridge.incidentintake.domain.IncidentStatus;
import com.everbridge.incidentintake.domain.Severity;
import com.everbridge.incidentintake.repository.IncidentEventRepository;
import com.everbridge.incidentintake.repository.IncidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class IncidentControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private IncidentEventRepository incidentEventRepository;

    @BeforeEach
    void clearRepository() {
        incidentEventRepository.deleteAll();
        incidentRepository.deleteAll();
    }

    @Test
    void createsIncidentAndReturnsCreatedResponse() throws Exception {
        CreateIncidentRequest request = new CreateIncidentRequest(
                "Facility power outage",
                "Backup generator failed during storm response",
                Severity.HIGH,
                "ops-dispatch",
                "storm-123"
        );

        mockMvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.matchesPattern(".*/incidents/[0-9a-fA-F\\-]+")))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.title").value("Facility power outage"))
                .andExpect(jsonPath("$.severity").value("HIGH"))
                .andExpect(jsonPath("$.status").value("REPORTED"))
                .andExpect(jsonPath("$.reportedBy").value("ops-dispatch"))
                .andExpect(jsonPath("$.externalReferenceId").value("storm-123"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        assertThat(incidentRepository.findAll())
                .singleElement()
                .satisfies(incident -> {
                    assertThat(incident.getStatus()).isEqualTo(IncidentStatus.REPORTED);
                    assertThat(incident.getTitle()).isEqualTo("Facility power outage");
                });
    }

    @Test
    void returnsExistingIncidentWhenExternalReferenceIdIsRetried() throws Exception {
        CreateIncidentRequest request = new CreateIncidentRequest(
                "Facility power outage",
                "Backup generator failed during storm response",
                Severity.HIGH,
                "ops-dispatch",
                "storm-123"
        );

        String firstResponse = mockMvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String createdId = objectMapper.readTree(firstResponse).get("id").asText();

        mockMvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Location"))
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.status").value("REPORTED"))
                .andExpect(jsonPath("$.externalReferenceId").value("storm-123"));

        assertThat(incidentRepository.findAll())
                .singleElement()
                .extracting(Incident::getId)
                .asString()
                .isEqualTo(createdId);
    }

    @Test
    void createsDistinctIncidentsWhenExternalReferenceIdIsAbsent() throws Exception {
        CreateIncidentRequest request = new CreateIncidentRequest(
                "Facility power outage",
                "Backup generator failed during storm response",
                Severity.HIGH,
                "ops-dispatch",
                null
        );

        String firstResponse = mockMvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String firstId = objectMapper.readTree(firstResponse).get("id").asText();

        mockMvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", not(firstId)));

        assertThat(incidentRepository.findAll()).hasSize(2);
    }

    @Test
    void rejectsRequestWithMissingRequiredFields() throws Exception {
        String request = """
                {
                  "description": "No title, severity, or reporter"
                }
                """;

        mockMvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.path").value("/incidents"))
                .andExpect(jsonPath("$.details.length()").value(3))
                .andExpect(jsonPath("$.details[0].field").value("reportedBy"))
                .andExpect(jsonPath("$.details[0].message").value("must not be blank"))
                .andExpect(jsonPath("$.details[1].field").value("severity"))
                .andExpect(jsonPath("$.details[1].message").value("must not be null"))
                .andExpect(jsonPath("$.details[2].field").value("title"))
                .andExpect(jsonPath("$.details[2].message").value("must not be blank"));

        assertThat(incidentRepository.findAll()).isEmpty();
    }

    @Test
    void rejectsRequestWithInvalidSeverityValue() throws Exception {
        String request = """
                {
                  "title": "Facility power outage",
                  "severity": "URGENT",
                  "reportedBy": "ops-dispatch"
                }
                """;

        mockMvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("MALFORMED_REQUEST"))
                .andExpect(jsonPath("$.message").value("Request body is malformed or contains invalid values"))
                .andExpect(jsonPath("$.path").value("/incidents"))
                .andExpect(jsonPath("$.details").doesNotExist());

        assertThat(incidentRepository.findAll()).isEmpty();
    }

    @Test
    void rejectsMalformedJsonRequest() throws Exception {
        String request = """
                {
                  "title": "Facility power outage",
                  "severity": "HIGH",
                  "reportedBy":
                }
                """;

        mockMvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("MALFORMED_REQUEST"))
                .andExpect(jsonPath("$.message").value("Request body is malformed or contains invalid values"))
                .andExpect(jsonPath("$.path").value("/incidents"))
                .andExpect(jsonPath("$.details").doesNotExist());

        assertThat(incidentRepository.findAll()).isEmpty();
    }

    @Test
    void retrievesIncidentById() throws Exception {
        Incident incident = incidentRepository.save(new Incident(
                "Security alarm",
                "Badge access triggered after hours",
                Severity.MEDIUM,
                "security-console",
                "alarm-4242"
        ));

        mockMvc.perform(get("/incidents/{id}", incident.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(incident.getId().toString()))
                .andExpect(jsonPath("$.title").value("Security alarm"))
                .andExpect(jsonPath("$.severity").value("MEDIUM"))
                .andExpect(jsonPath("$.status").value("REPORTED"));
    }

    @Test
    void returnsNotFoundForUnknownIncidentId() throws Exception {
        UUID incidentId = UUID.randomUUID();

        mockMvc.perform(get("/incidents/{id}", incidentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Incident not found"))
                .andExpect(jsonPath("$.path").value("/incidents/" + incidentId))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void listsAllIncidentsWhenNoSeverityFilterIsProvided() throws Exception {
        incidentRepository.save(new Incident(
                "Security alarm",
                null,
                Severity.MEDIUM,
                "security-console",
                "alarm-4242"
        ));
        incidentRepository.save(new Incident(
                "Facility power outage",
                null,
                Severity.HIGH,
                "ops-dispatch",
                "storm-123"
        ));

        mockMvc.perform(get("/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Security alarm"))
                .andExpect(jsonPath("$[1].title").value("Facility power outage"));
    }

    @Test
    void filtersIncidentsBySeverity() throws Exception {
        incidentRepository.save(new Incident(
                "Security alarm",
                null,
                Severity.MEDIUM,
                "security-console",
                "alarm-4242"
        ));
        incidentRepository.save(new Incident(
                "Facility power outage",
                null,
                Severity.HIGH,
                "ops-dispatch",
                "storm-123"
        ));
        incidentRepository.save(new Incident(
                "Regional network outage",
                null,
                Severity.HIGH,
                "noc-operator",
                "network-9090"
        ));

        mockMvc.perform(get("/incidents").param("severity", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Facility power outage"))
                .andExpect(jsonPath("$[1].title").value("Regional network outage"));
    }

    @Test
    void updatesIncidentStatusAndReturnsUpdatedIncident() throws Exception {
        Incident incident = incidentRepository.save(new Incident(
                "Facility power outage",
                "Backup generator failed during storm response",
                Severity.HIGH,
                "ops-dispatch",
                "storm-123"
        ));

        UpdateIncidentStatusRequest request = new UpdateIncidentStatusRequest(
                IncidentStatus.IN_PROGRESS,
                "dispatcher-1",
                "Assigned to response team"
        );

        mockMvc.perform(patch("/incidents/{id}/status", incident.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(incident.getId().toString()))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        assertThat(incidentRepository.findById(incident.getId()))
                .get()
                .extracting(Incident::getStatus)
                .isEqualTo(IncidentStatus.IN_PROGRESS);
    }

    @Test
    void returnsHistoryIncludingCreatedAndStatusChangedEvents() throws Exception {
        String createResponse = mockMvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateIncidentRequest(
                                "Facility power outage",
                                "Backup generator failed during storm response",
                                Severity.HIGH,
                                "ops-dispatch",
                                "storm-123"
                        ))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String incidentId = objectMapper.readTree(createResponse).get("id").asText();

        mockMvc.perform(patch("/incidents/{id}/status", incidentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateIncidentStatusRequest(
                                IncidentStatus.IN_PROGRESS,
                                "dispatcher-1",
                                "Assigned to response team"
                        ))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/incidents/{id}/events", incidentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].eventType").value(IncidentEventType.CREATED.name()))
                .andExpect(jsonPath("$[0].actor").value("ops-dispatch"))
                .andExpect(jsonPath("$[0].toStatus").value("REPORTED"))
                .andExpect(jsonPath("$[1].eventType").value(IncidentEventType.STATUS_CHANGED.name()))
                .andExpect(jsonPath("$[1].actor").value("dispatcher-1"))
                .andExpect(jsonPath("$[1].fromStatus").value("REPORTED"))
                .andExpect(jsonPath("$[1].toStatus").value("IN_PROGRESS"))
                .andExpect(jsonPath("$[1].message").value("Assigned to response team"));
    }

    @Test
    void returnsNotFoundWhenUpdatingUnknownIncidentStatus() throws Exception {
        UUID incidentId = UUID.randomUUID();

        mockMvc.perform(patch("/incidents/{id}/status", incidentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateIncidentStatusRequest(
                                IncidentStatus.IN_PROGRESS,
                                "dispatcher-1",
                                "Assigned to response team"
                        ))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/incidents/" + incidentId + "/status"));
    }

    @Test
    void returnsNotFoundWhenRetrievingHistoryForUnknownIncident() throws Exception {
        UUID incidentId = UUID.randomUUID();

        mockMvc.perform(get("/incidents/{id}/events", incidentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/incidents/" + incidentId + "/events"));
    }
}
