package org.example.support.domain.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class CustomerEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;

    @OneToMany(mappedBy = "customer")
    private List<SupportTicketEntity> tickets = new ArrayList<>();

    protected CustomerEntity() {}
    public CustomerEntity(String name, String email) { this.name = name; this.email = email; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public List<SupportTicketEntity> getTickets() { return tickets; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
}
