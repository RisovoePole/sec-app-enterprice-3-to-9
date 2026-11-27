package org.example.support.demo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.example.support.lab5.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("lab5")
public class Lab5RelationsRunner implements CommandLineRunner {
    private final EntityManagerFactory emf;
    public Lab5RelationsRunner(EntityManagerFactory emf) { this.emf = emf; }

    @Override
    public void run(String... args) {
        manyToOne(); bidirectional(); cascadePersist(); orphanRemoval(); oneToOne(); manyToMany(); embeddable();
    }

    void tx(java.util.function.Consumer<EntityManager> work) {
        EntityManager em = emf.createEntityManager();
        try { em.getTransaction().begin(); work.accept(em); em.getTransaction().commit(); }
        catch (RuntimeException e) { if (em.getTransaction().isActive()) em.getTransaction().rollback(); throw e; }
        finally { em.close(); }
    }

    void manyToOne() {
        System.out.println("\n=== LAB5: many-to-one owning side ===");
        final Long[] ids = new Long[3];
        tx(em -> {
            CustomerDemo c1 = new CustomerDemo("C1", new Address("Chisinau","Main")); CustomerDemo c2 = new CustomerDemo("C2", new Address("Balti","North"));
            OrderDemo o = new OrderDemo("NEW"); o.setCustomer(c1); em.persist(c1); em.persist(c2); em.persist(o); em.flush();
            ids[0]=o.getId(); ids[1]=c2.getId();
        });
        tx(em -> { OrderDemo o = em.find(OrderDemo.class, ids[0]); CustomerDemo c2 = em.find(CustomerDemo.class, ids[1]); o.setCustomer(c2); em.flush(); System.out.println("changed owning side -> expect UPDATE lab5_orders.customer_id"); });
    }

    void bidirectional() {
        System.out.println("\n=== LAB5: bidirectional inverse vs helper ===");
        tx(em -> {
            CustomerDemo c = new CustomerDemo("C3", new Address("Cahul","South")); OrderDemo o = new OrderDemo("NEW"); em.persist(c); em.persist(o); em.flush();
            c.getOrders().add(o); // inverse only
            em.flush(); System.out.println("added only to inverse collection -> no FK update expected");
            o.setCustomer(c); em.flush(); System.out.println("set owning side -> FK update expected");
        });
    }

    void cascadePersist() {
        System.out.println("\n=== LAB5: cascade persist ===");
        tx(em -> {
            OrderDemo o = new OrderDemo("NEW"); o.addItem(new OrderItemDemo("Book",1));
            System.out.println("contains item before persist=" + em.contains(o.getItems().get(0)));
            em.persist(o); em.flush();
            System.out.println("contains item after persist=" + em.contains(o.getItems().get(0)));
        });
    }

    void orphanRemoval() {
        System.out.println("\n=== LAB5: orphanRemoval ===");
        final Long[] id = new Long[1];
        tx(em -> { OrderDemo o=new OrderDemo("NEW"); o.addItem(new OrderItemDemo("Pen",2)); em.persist(o); em.flush(); id[0]=o.getId(); });
        tx(em -> { OrderDemo o=em.find(OrderDemo.class,id[0]); OrderItemDemo item=o.getItems().get(0); o.removeItem(item); em.flush(); System.out.println("removed child -> expect DELETE order_items"); });
    }

    void oneToOne() {
        System.out.println("\n=== LAB5: one-to-one ===");
        tx(em -> { CustomerDemo c=new CustomerDemo("C4", new Address("Orhei","Center")); em.persist(c); CustomerProfileDemo p=new CustomerProfileDemo("+373600000", c); em.persist(p); em.flush(); System.out.println("persisted profile with unique customer FK"); });
    }

    void manyToMany() {
        System.out.println("\n=== LAB5: many-to-many join table ===");
        tx(em -> { StudentDemo s=new StudentDemo("Student"); CourseDemo c=new CourseDemo("JPA"); em.persist(s); em.persist(c); em.flush(); s.addCourse(c); em.flush(); System.out.println("added course -> expect INSERT into join table only"); });
    }

    void embeddable() {
        System.out.println("\n=== LAB5: embeddable ===");
        final Long[] id = new Long[1];
        tx(em -> { CustomerDemo c=new CustomerDemo("C5", new Address("Soroca","Old")); em.persist(c); em.flush(); id[0]=c.getId(); });
        tx(em -> { CustomerDemo c=em.find(CustomerDemo.class,id[0]); c.getAddress().setCity("Comrat"); em.flush(); System.out.println("changed embedded value -> expect UPDATE customers"); });
    }
}
