package org.example.support.dto.request;
import jakarta.validation.constraints.NotBlank;
public record AddCommentRequest(@NotBlank String author, @NotBlank String text) {}
