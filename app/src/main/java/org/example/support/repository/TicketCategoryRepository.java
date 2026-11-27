package org.example.support.repository;
import java.util.Optional;
import org.example.support.domain.entity.TicketCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TicketCategoryRepository extends JpaRepository<TicketCategoryEntity, Long> {
    Optional<TicketCategoryEntity> findByName(String name);
}
