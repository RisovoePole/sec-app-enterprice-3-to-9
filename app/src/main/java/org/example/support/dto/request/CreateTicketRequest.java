package org.example.support.dto.request;
import jakarta.validation.constraints.*;
public record CreateTicketRequest(
    @NotNull Long customerId,
    @NotNull Long categoryId,
    @NotBlank String subject,
    @Min(1) @Max(5) int priorityValue
) {}
