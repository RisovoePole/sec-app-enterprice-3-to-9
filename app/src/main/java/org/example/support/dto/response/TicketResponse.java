package org.example.support.dto.response;
import java.time.LocalDateTime;
import java.util.List;
public record TicketResponse(Long id, String subject, String priority, String status, String resolution,
                             LocalDateTime createdAt, Long customerId, Long agentId, Long categoryId,
                             List<CommentResponse> comments) {}
