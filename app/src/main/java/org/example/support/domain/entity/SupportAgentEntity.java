package org.example.support.domain.entity;

import jakarta.persistence.*;
import org.example.support.domain.enums.AgentStatus;

@Entity
@Table(name = "support_agents")
public class SupportAgentEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AgentStatus status;

    protected SupportAgentEntity() {}
    public SupportAgentEntity(String name, String email, AgentStatus status) { this.name = name; this.email = email; this.status = status; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public AgentStatus getStatus() { return status; }
    public void setStatus(AgentStatus status) { this.status = status; }
}
