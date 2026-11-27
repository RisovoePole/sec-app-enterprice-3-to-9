package org.example.support.mapper;

import java.util.List;
import org.example.support.domain.entity.*;
import org.example.support.dto.response.*;

public class DtoMapper {
    private DtoMapper() {}

    public static CustomerResponse toResponse(CustomerEntity e) { return new CustomerResponse(e.getId(), e.getName(), e.getEmail()); }
    public static AgentResponse toResponse(SupportAgentEntity e) { return new AgentResponse(e.getId(), e.getName(), e.getEmail(), e.getStatus().name()); }
    public static CommentResponse toResponse(SupportCommentEntity c) { return new CommentResponse(c.getId(), c.getAuthor(), c.getText(), c.getCreatedAt()); }
    public static TicketResponse toResponse(SupportTicketEntity t) {
        List<CommentResponse> comments = t.getComments().stream().map(DtoMapper::toResponse).toList();
        return new TicketResponse(t.getId(), t.getSubject(), t.getPriority().name(), t.getStatus().name(), t.getResolution(),
                t.getCreatedAt(), t.getCustomer().getId(), t.getAgent() == null ? null : t.getAgent().getId(), t.getCategory().getId(), comments);
    }
}
