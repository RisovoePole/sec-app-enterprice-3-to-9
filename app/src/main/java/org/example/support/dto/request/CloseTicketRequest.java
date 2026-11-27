package org.example.support.dto.request;
import jakarta.validation.constraints.NotBlank;
public record CloseTicketRequest(@NotBlank String resolution) {}
