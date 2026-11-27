package org.example.support.demo;

import org.example.support.domain.entity.*;
import org.example.support.domain.enums.AgentStatus;
import org.example.support.domain.enums.TicketStatus;
import org.example.support.exception.BusinessConflictException;
import org.example.support.repository.*;
import org.example.support.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("lab6")
public class Lab6ConsoleRunner implements CommandLineRunner {
    private final TicketService ticketService;
    private final TicketAssignmentService assignmentService;
    private final ReferenceDataService refService;
    private final CustomerRepository customerRepository;
    private final SupportAgentRepository agentRepository;
    private final TicketCategoryRepository categoryRepository;
    private final SupportTicketRepository ticketRepository;
    private final SupportCommentRepository commentRepository;

    public Lab6ConsoleRunner(TicketService ticketService, TicketAssignmentService assignmentService, ReferenceDataService refService,
                             CustomerRepository customerRepository, SupportAgentRepository agentRepository, TicketCategoryRepository categoryRepository,
                             SupportTicketRepository ticketRepository, SupportCommentRepository commentRepository) {
        this.ticketService = ticketService; this.assignmentService = assignmentService; this.refService = refService;
        this.customerRepository = customerRepository; this.agentRepository = agentRepository; this.categoryRepository = categoryRepository;
        this.ticketRepository = ticketRepository; this.commentRepository = commentRepository;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n=== LAB6 Support Ticket scenarios ===");
        cleanup();

        CustomerEntity customer = refService.createCustomer("Victor", "victor@example.com");
        SupportAgentEntity agent = refService.createAgent("Alice Agent", "alice@support.local", true);
        TicketCategoryEntity category = refService.createCategory("Billing");

        System.out.println("\n-- Scenario 1: open NORMAL and HIGH ticket --");
        SupportTicketEntity normal = ticketService.openTicket(customer.getId(), category.getId(), "Cannot change email", 2);
        SupportTicketEntity high = ticketService.openTicket(customer.getId(), category.getId(), "Payment failed", 5);
        printTicket(normal);
        printTicket(high);

        System.out.println("\n-- Scenario 2: assign agent --");
        high = assignmentService.assign(high.getId(), agent.getId());
        printTicket(high);

        System.out.println("\n-- Scenario 3: add comments and close ticket --");
        ticketService.addComment(high.getId(), "customer", "I was charged twice");
        ticketService.addComment(high.getId(), "agent", "Refund initiated");
        high = ticketService.closeTicket(high.getId(), "Refund completed and confirmed");
        printTicket(high);
        System.out.println("comments=" + ticketRepository.findById(high.getId()).orElseThrow().getComments().size());

        System.out.println("\n-- Scenario 4: close without resolution (error) --");
        SupportTicketEntity broken = ticketService.openTicket(customer.getId(), category.getId(), "App crash", 4);
        broken = assignmentService.assign(broken.getId(), agent.getId());
        try {
            ticketService.closeTicket(broken.getId(), " ");
        } catch (BusinessConflictException e) {
            System.out.println("EXPECTED ERROR: " + e.getMessage());
        }

        System.out.println("\n-- Repository queries --");
        System.out.println("OPEN HIGH tickets: " + ticketService.openHigh().size());
        System.out.println("Agent IN_PROGRESS tickets: " + ticketService.byAgentAndStatus(agent.getId(), TicketStatus.IN_PROGRESS).size());
    }

    private void cleanup() {
        commentRepository.deleteAllInBatch();
        ticketRepository.deleteAllInBatch();
        categoryRepository.deleteAllInBatch();
        agentRepository.deleteAllInBatch();
        customerRepository.deleteAllInBatch();
    }

    private void printTicket(SupportTicketEntity t) {
        System.out.println("ticket id=" + t.getId() + " subject=" + t.getSubject() + " priority=" + t.getPriority() +
                " status=" + t.getStatus() + " agent=" + (t.getAgent() == null ? "null" : t.getAgent().getName()) +
                " resolution=" + t.getResolution());
    }
}
