package org.example.support.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.example.support.domain.enums.TicketStatus;
import org.example.support.dto.request.*;
import org.example.support.dto.response.TicketResponse;
import org.example.support.mapper.DtoMapper;
import org.example.support.service.TicketAssignmentService;
import org.example.support.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService ticketService;
    private final TicketAssignmentService assignmentService;

    public TicketController(TicketService ticketService, TicketAssignmentService assignmentService) {
        this.ticketService = ticketService;
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public List<TicketResponse> list(@RequestParam(required = false) TicketStatus status) {
        return ticketService.list(status).stream().map(DtoMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public TicketResponse get(@PathVariable Long id) { return DtoMapper.toResponse(ticketService.getById(id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse create(@Valid @RequestBody CreateTicketRequest request) {
        return DtoMapper.toResponse(ticketService.openTicket(request.customerId(), request.categoryId(), request.subject(), request.priorityValue()));
    }

    @PutMapping("/{id}/assign")
    public TicketResponse assign(@PathVariable Long id, @Valid @RequestBody AssignTicketRequest request) {
        return DtoMapper.toResponse(assignmentService.assign(id, request.agentId()));
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse addComment(@PathVariable Long id, @Valid @RequestBody AddCommentRequest request) {
        ticketService.addComment(id, request.author(), request.text());
        return DtoMapper.toResponse(ticketService.getById(id));
    }

    @PutMapping("/{id}/close")
    public TicketResponse close(@PathVariable Long id, @Valid @RequestBody CloseTicketRequest request) {
        return DtoMapper.toResponse(ticketService.closeTicket(id, request.resolution()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { ticketService.deleteTicket(id); }
}
