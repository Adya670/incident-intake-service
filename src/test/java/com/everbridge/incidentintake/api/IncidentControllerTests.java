package com.everbridge.incidentintake.api;

import com.everbridge.incidentintake.domain.IncidentStatus;
import com.everbridge.incidentintake.domain.Severity;
import com.everbridge.incidentintake.repository.IncidentRepository;
import org.junit.jupiter.api.BeforeEach;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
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

    @BeforeEach
    void clearRepository() {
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
    void rejectsRequestWithMissingRequiredFields() throws Exception {
        String request = """
                {
                  "description": "No title, severity, or reporter"
                }
                """;

        mockMvc.perform(post("/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        assertThat(incidentRepository.findAll()).isEmpty();
    }
}
