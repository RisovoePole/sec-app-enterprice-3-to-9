package org.example.support.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path,
                            List<FieldErrorItem> fieldErrors) {
    public record FieldErrorItem(String field, String message) {}
}
