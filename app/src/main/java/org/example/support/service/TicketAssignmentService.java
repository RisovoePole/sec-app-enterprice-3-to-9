package org.example.support.service;

import org.example.support.domain.entity.SupportAgentEntity;
import org.example.support.domain.entity.SupportTicketEntity;
import org.example.support.domain.enums.AgentStatus;
import org.example.support.domain.enums.TicketStatus;
import org.example.support.exception.BusinessConflictException;
import org.example.support.exception.NotFoundException;
import org.example.support.repository.SupportAgentRepository;
import org.example.support.repository.SupportTicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketAssignmentService {
    private final SupportTicketRepository ticketRepository;
    private final SupportAgentRepository agentRepository;

    public TicketAssignmentService(SupportTicketRepository ticketRepository, SupportAgentRepository agentRepository) {
        this.ticketRepository = ticketRepository;
        this.agentRepository = agentRepository;
    }

    @Transactional
    public SupportTicketEntity assign(Long ticketId, Long agentId) {
        SupportTicketEntity ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new NotFoundException("Ticket not found: " + ticketId));
        SupportAgentEntity agent = agentRepository.findById(agentId).orElseThrow(() -> new NotFoundException("Agent not found: " + agentId));
        if (agent.getStatus() != AgentStatus.ACTIVE) throw new BusinessConflictException("Only ACTIVE agent can be assigned");
        if (ticket.getStatus() == TicketStatus.CLOSED) throw new BusinessConflictException("Cannot assign CLOSED ticket");
        ticket.setAgent(agent);
        if (ticket.getStatus() == TicketStatus.OPEN) ticket.setStatus(TicketStatus.IN_PROGRESS);
        return ticket;
    }
}
