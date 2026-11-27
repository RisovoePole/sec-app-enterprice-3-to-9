package org.example.support.domain.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_comments")
public class SupportCommentEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private SupportTicketEntity ticket;

    @Column(nullable = false, length = 2000)
    private String text;

    @Column(nullable = false)
    private String author;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected SupportCommentEntity() {}
    public SupportCommentEntity(String text, String author, LocalDateTime createdAt) {
        this.text = text; this.author = author; this.createdAt = createdAt;
    }
    public Long getId() { return id; }
    public SupportTicketEntity getTicket() { return ticket; }
    public void setTicket(SupportTicketEntity ticket) { this.ticket = ticket; }
    public String getText() { return text; }
    public String getAuthor() { return author; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
