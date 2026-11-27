package org.example.support.demo;

import java.math.BigDecimal;
import org.example.support.domain.Order;
import org.example.support.repository.OrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"jdbc","jpa"})
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true", matchIfMissing = true)
public class OrderDemoRunner implements CommandLineRunner {
    private final OrderRepository repo;

    public OrderDemoRunner(OrderRepository repo) { this.repo = repo; }

    @Override
    public void run(String... args) {
        Order order = new Order(201L, "student@example.com", "Support Plan", 1, new BigDecimal("99.00"), "NEW");
        repo.save(order);
        System.out.println("[DEMO] saved/found: " + repo.findById(201L).orElse(null));
        System.out.println("[DEMO] repo=" + repo.getClass().getSimpleName());
    }
}
