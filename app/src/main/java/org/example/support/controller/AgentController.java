package org.example.support.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.example.support.dto.request.CreateAgentRequest;
import org.example.support.dto.response.AgentResponse;
import org.example.support.mapper.DtoMapper;
import org.example.support.service.ReferenceDataService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agents")
public class AgentController {
    private final ReferenceDataService refService;
    public AgentController(ReferenceDataService refService) { this.refService = refService; }

    @GetMapping
    public List<AgentResponse> list() { return refService.agents().stream().map(DtoMapper::toResponse).toList(); }

    @GetMapping("/{id}")
    public AgentResponse get(@PathVariable Long id) { return DtoMapper.toResponse(refService.getAgent(id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgentResponse create(@Valid @RequestBody CreateAgentRequest request) {
        return DtoMapper.toResponse(refService.createAgent(request.name(), request.email(), request.active()));
    }
}
