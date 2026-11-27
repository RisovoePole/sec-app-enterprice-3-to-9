package org.example.support.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.example.support.domain.Order;
import org.example.support.domain.entity.OrderEntity;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("jpa")
public class JpaOrderRepository implements OrderRepository {
    private final EntityManagerFactory emf;

    public JpaOrderRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public void save(Order order) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            OrderEntity entity = new OrderEntity(order.id(), order.customerEmail(), order.product(), order.quantity(), order.total(), order.status());
            OrderEntity existing = em.find(OrderEntity.class, order.id());
            if (existing == null) em.persist(entity);
            else {
                existing.setTotal(order.total());
                existing.setStatus(order.status());
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Order> findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            OrderEntity e = em.find(OrderEntity.class, id);
            if (e == null) return Optional.empty();
            return Optional.of(new Order(e.getId(), e.getCustomerEmail(), e.getProduct(), e.getQuantity(), e.getTotal(), e.getStatus()));
        } finally {
            em.close();
        }
    }

    public EntityManagerFactory getEmf() { return emf; }
}
