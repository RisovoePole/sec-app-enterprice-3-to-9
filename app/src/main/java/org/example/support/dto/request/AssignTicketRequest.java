package org.example.support.dto.request;
import jakarta.validation.constraints.NotNull;
public record AssignTicketRequest(@NotNull Long agentId) {}
