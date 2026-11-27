package org.example.support.repository;
import java.util.Optional;
import org.example.support.domain.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {
    Optional<CustomerEntity> findByEmail(String email);
}
