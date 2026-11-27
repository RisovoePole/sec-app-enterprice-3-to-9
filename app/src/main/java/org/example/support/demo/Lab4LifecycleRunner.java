package org.example.support.demo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import org.example.support.domain.entity.OrderEntity;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("lab4")
public class Lab4LifecycleRunner implements CommandLineRunner {
    private final EntityManagerFactory emf;
    public Lab4LifecycleRunner(EntityManagerFactory emf) { this.emf = emf; }

    @Override
    public void run(String... args) {
        seed();
        findTwice();
        clearThenFind();
        dirtyChecking();
        detachChange();
        mergeDetached();
        flushClearBatch();
    }

    private void seed() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            OrderEntity e = em.find(OrderEntity.class, 201L);
            if (e == null) em.persist(new OrderEntity(201L, "student@example.com", "Support Plan", 1, new BigDecimal("99.00"), "NEW"));
            em.getTransaction().commit();
        } finally { em.close(); }
    }

    private void findTwice() {
        System.out.println("\n=== LAB4: find twice ===");
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            OrderEntity a = em.find(OrderEntity.class, 201L);
            OrderEntity b = em.find(OrderEntity.class, 201L);
            System.out.println("same instance=" + (a == b));
            em.getTransaction().commit();
        } finally { em.close(); }
    }

    private void clearThenFind() {
        System.out.println("\n=== LAB4: clear + find ===");
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            OrderEntity a = em.find(OrderEntity.class, 201L);
            em.clear();
            OrderEntity b = em.find(OrderEntity.class, 201L);
            System.out.println("same instance after clear=" + (a == b));
            em.getTransaction().commit();
        } finally { em.close(); }
    }

    private void dirtyChecking() {
        System.out.println("\n=== LAB4: dirty checking ===");
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            OrderEntity a = em.find(OrderEntity.class, 201L);
            a.setTotal(new BigDecimal("149.00"));
            System.out.println("changed total, no save/update/merge call");
            em.getTransaction().commit();
        } finally { em.close(); }
    }

    private void detachChange() {
        System.out.println("\n=== LAB4: detach + change ===");
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            OrderEntity a = em.find(OrderEntity.class, 201L);
            em.detach(a);
            a.setTotal(new BigDecimal("199.00"));
            System.out.println("detached changed total, expect no UPDATE");
            em.getTransaction().commit();
        } finally { em.close(); }
    }

    private void mergeDetached() {
        System.out.println("\n=== LAB4: merge detached ===");
        EntityManager em1 = emf.createEntityManager();
        OrderEntity detached;
        try {
            em1.getTransaction().begin();
            detached = em1.find(OrderEntity.class, 201L);
            em1.getTransaction().commit();
        } finally { em1.close(); }
        detached.setStatus("MERGED");
        EntityManager em2 = emf.createEntityManager();
        try {
            em2.getTransaction().begin();
            OrderEntity managed = em2.merge(detached);
            System.out.println("contains detached=" + em2.contains(detached) + ", contains managed=" + em2.contains(managed));
            em2.getTransaction().commit();
        } finally { em2.close(); }
    }

    private void flushClearBatch() {
        System.out.println("\n=== LAB4: flush+clear batch ===");
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            for (int i = 1; i <= 6; i++) {
                long id = 300L + i;
                OrderEntity e = em.find(OrderEntity.class, id);
                if (e == null) em.persist(new OrderEntity(id, "batch"+i+"@example.com", "Batch", 1, new BigDecimal("10.00"), "NEW"));
                if (i % 3 == 0) { em.flush(); em.clear(); System.out.println("flushed and cleared at i=" + i); }
            }
            em.getTransaction().commit();
        } finally { em.close(); }
    }
}
