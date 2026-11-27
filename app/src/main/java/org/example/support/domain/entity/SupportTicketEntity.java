package org.example.support.domain.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.example.support.domain.enums.TicketPriority;
import org.example.support.domain.enums.TicketStatus;

@Entity
@Table(name = "support_tickets")
public class SupportTicketEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status;

    @Column(length = 2000)
    private String resolution;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private SupportAgentEntity agent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private TicketCategoryEntity category;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SupportCommentEntity> comments = new ArrayList<>();

    protected SupportTicketEntity() {}

    public SupportTicketEntity(String subject, TicketPriority priority, TicketStatus status, LocalDateTime createdAt,
                               CustomerEntity customer, TicketCategoryEntity category) {
        this.subject = subject;
        this.priority = priority;
        this.status = status;
        this.createdAt = createdAt;
        this.customer = customer;
        this.category = category;
    }

    public void addComment(SupportCommentEntity comment) {
        comments.add(comment);
        comment.setTicket(this);
    }

    public void removeComment(SupportCommentEntity comment) {
        comments.remove(comment);
        comment.setTicket(null);
    }

    public Long getId() { return id; }
    public String getSubject() { return subject; }
    public TicketPriority getPriority() { return priority; }
    public TicketStatus getStatus() { return status; }
    public String getResolution() { return resolution; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public CustomerEntity getCustomer() { return customer; }
    public SupportAgentEntity getAgent() { return agent; }
    public TicketCategoryEntity getCategory() { return category; }
    public List<SupportCommentEntity> getComments() { return comments; }

    public void setAgent(SupportAgentEntity agent) { this.agent = agent; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public void setResolution(String resolution) { this.resolution = resolution; }
}
