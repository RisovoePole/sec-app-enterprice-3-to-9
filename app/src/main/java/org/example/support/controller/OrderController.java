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

// Lab 9 naming compatibility: in our variant the main business resource evolved into SupportTicket.
// This controller exposes the same resource as /api/orders for security lab checks.
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final TicketService ticketService;
    private final TicketAssignmentService assignmentService;
    public OrderController(TicketService ticketService, TicketAssignmentService assignmentService) {
        this.ticketService = ticketService; this.assignmentService = assignmentService;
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
    @PutMapping("/{id}")
    public TicketResponse update(@PathVariable Long id, @Valid @RequestBody CloseTicketRequest request) {
        // For lab9 PUT demo we perform a meaningful business state change: close order/ticket.
        return DtoMapper.toResponse(ticketService.closeTicket(id, request.resolution()));
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { ticketService.deleteTicket(id); }
}
