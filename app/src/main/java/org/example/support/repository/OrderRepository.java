package org.example.support.repository;

import org.example.support.domain.Order;
import java.util.Optional;

public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(Long id);
}
