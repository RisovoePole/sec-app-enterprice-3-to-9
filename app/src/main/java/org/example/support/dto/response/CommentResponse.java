package org.example.support.dto.response;
import java.time.LocalDateTime;
public record CommentResponse(Long id, String author, String text, LocalDateTime createdAt) {}
