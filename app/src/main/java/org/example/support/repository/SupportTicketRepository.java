package org.example.support.repository;

import java.util.List;
import org.example.support.domain.entity.SupportTicketEntity;
import org.example.support.domain.enums.TicketPriority;
import org.example.support.domain.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SupportTicketRepository extends JpaRepository<SupportTicketEntity, Long> {
    // derived query for business search
    List<SupportTicketEntity> findByStatusAndPriority(TicketStatus status, TicketPriority priority);

    @Query("select t from SupportTicketEntity t where t.agent.id = :agentId and t.status = :status")
    List<SupportTicketEntity> findByAgentAndStatus(@Param("agentId") Long agentId, @Param("status") TicketStatus status);

    List<SupportTicketEntity> findByStatus(TicketStatus status);
}
