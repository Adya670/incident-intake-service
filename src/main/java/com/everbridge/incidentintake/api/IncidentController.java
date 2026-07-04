package com.everbridge.incidentintake.api;

import com.everbridge.incidentintake.domain.Severity;
import com.everbridge.incidentintake.service.CreateIncidentResult;
import com.everbridge.incidentintake.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @PostMapping
    public ResponseEntity<IncidentResponse> createIncident(@Valid @RequestBody CreateIncidentRequest request) {
        CreateIncidentResult result = incidentService.createIncident(request);
        IncidentResponse response = IncidentResponse.from(result.incident());

        if (!result.created()) {
            return ResponseEntity.ok(response);
        }

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.status(HttpStatus.CREATED).location(location).body(response);
    }

    @GetMapping("/{id}")
    public IncidentResponse getIncident(@PathVariable UUID id) {
        return IncidentResponse.from(incidentService.getIncident(id));
    }

    @GetMapping
    public List<IncidentResponse> listIncidents(@RequestParam(required = false) Severity severity) {
        return incidentService.listIncidents(severity)
                .stream()
                .map(IncidentResponse::from)
                .toList();
    }

    @PatchMapping("/{id}/status")
    public IncidentResponse updateIncidentStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateIncidentStatusRequest request
    ) {
        return IncidentResponse.from(incidentService.updateIncidentStatus(id, request));
    }

    @GetMapping("/{id}/events")
    public List<IncidentEventResponse> getIncidentEvents(@PathVariable UUID id) {
        return incidentService.getIncidentEvents(id)
                .stream()
                .map(IncidentEventResponse::from)
                .toList();
    }
}
