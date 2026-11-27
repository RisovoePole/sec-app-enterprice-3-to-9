package org.example.support.repository;
import java.util.List;
import org.example.support.domain.entity.SupportAgentEntity;
import org.example.support.domain.enums.AgentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SupportAgentRepository extends JpaRepository<SupportAgentEntity, Long> {
    List<SupportAgentEntity> findByStatus(AgentStatus status);
}
