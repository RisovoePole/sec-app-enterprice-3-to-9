package org.example.support.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ticket_categories")
public class TicketCategoryEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String name;

    protected TicketCategoryEntity() {}
    public TicketCategoryEntity(String name) { this.name = name; }
    public Long getId() { return id; }
    public String getName() { return name; }
}
