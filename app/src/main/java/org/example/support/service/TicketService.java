package org.example.support.service;

import java.time.LocalDateTime;
import java.util.List;
import org.example.support.domain.entity.*;
import org.example.support.domain.enums.TicketPriority;
import org.example.support.domain.enums.TicketStatus;
import org.example.support.exception.BusinessConflictException;
import org.example.support.exception.NotFoundException;
import org.example.support.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {
    private final SupportTicketRepository ticketRepository;
    private final CustomerRepository customerRepository;
    private final TicketCategoryRepository categoryRepository;
    private final SupportCommentRepository commentRepository;

    public TicketService(SupportTicketRepository ticketRepository, CustomerRepository customerRepository,
                         TicketCategoryRepository categoryRepository, SupportCommentRepository commentRepository) {
        this.ticketRepository = ticketRepository;
        this.customerRepository = customerRepository;
        this.categoryRepository = categoryRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional
    public SupportTicketEntity openTicket(Long customerId, Long categoryId, String subject, int priorityValue) {
        if (priorityValue < 1 || priorityValue > 5) throw new BusinessConflictException("priorityValue must be 1-5");
        CustomerEntity customer = customerRepository.findById(customerId).orElseThrow(() -> new NotFoundException("Customer not found: " + customerId));
        TicketCategoryEntity category = categoryRepository.findById(categoryId).orElseThrow(() -> new NotFoundException("Category not found: " + categoryId));
        TicketPriority priority = priorityValue >= 4 ? TicketPriority.HIGH : (priorityValue >= 2 ? TicketPriority.MEDIUM : TicketPriority.LOW);
        SupportTicketEntity ticket = new SupportTicketEntity(subject, priority, TicketStatus.OPEN, LocalDateTime.now(), customer, category);
        return ticketRepository.save(ticket);
    }

    @Transactional
    public SupportCommentEntity addComment(Long ticketId, String author, String text) {
        SupportTicketEntity ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new NotFoundException("Ticket not found: " + ticketId));
        if (ticket.getStatus() == TicketStatus.CLOSED) throw new BusinessConflictException("Cannot add comment to CLOSED ticket");
        SupportCommentEntity comment = new SupportCommentEntity(text, author, LocalDateTime.now());
        ticket.addComment(comment); // owning side/ticket helper keeps both sides consistent
        ticketRepository.save(ticket);
        return ticket.getComments().get(ticket.getComments().size() - 1);
    }

    @Transactional
    public SupportTicketEntity closeTicket(Long ticketId, String resolution) {
        SupportTicketEntity ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new NotFoundException("Ticket not found: " + ticketId));
        if (resolution == null || resolution.isBlank()) throw new BusinessConflictException("CLOSED requires resolution");
        if (ticket.getAgent() == null) throw new BusinessConflictException("CLOSED requires assigned agent");
        ticket.setResolution(resolution);
        ticket.setStatus(TicketStatus.CLOSED);
        return ticket;
    }

    @Transactional(readOnly = true)
    public SupportTicketEntity getById(Long id) {
        return ticketRepository.findById(id).orElseThrow(() -> new NotFoundException("Ticket not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<SupportTicketEntity> list(TicketStatus status) {
        return status == null ? ticketRepository.findAll() : ticketRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public List<SupportTicketEntity> openHigh() {
        return ticketRepository.findByStatusAndPriority(TicketStatus.OPEN, TicketPriority.HIGH);
    }

    @Transactional(readOnly = true)
    public List<SupportTicketEntity> byAgentAndStatus(Long agentId, TicketStatus status) {
        return ticketRepository.findByAgentAndStatus(agentId, status);
    }

    @Transactional
    public void deleteTicket(Long id) {
        SupportTicketEntity ticket = ticketRepository.findById(id).orElseThrow(() -> new NotFoundException("Ticket not found: " + id));
        if (ticket.getStatus() != TicketStatus.CLOSED) throw new BusinessConflictException("Only CLOSED ticket can be deleted via API demo rule");
        ticketRepository.delete(ticket);
    }
}
