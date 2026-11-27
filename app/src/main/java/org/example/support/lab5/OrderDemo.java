package org.example.support.lab5;
import jakarta.persistence.*;
import java.util.*;
@Entity @Table(name="lab5_orders")
public class OrderDemo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String status;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="customer_id") private CustomerDemo customer; // owning side
    @OneToMany(mappedBy="order", cascade=CascadeType.ALL, orphanRemoval=true) private List<OrderItemDemo> items = new ArrayList<>();
    protected OrderDemo() {}
    public OrderDemo(String status){this.status=status;}
    public Long getId(){return id;} public CustomerDemo getCustomer(){return customer;}
    public void setCustomer(CustomerDemo customer){this.customer=customer;} // owning side change
    public List<OrderItemDemo> getItems(){return items;}
    public void addItem(OrderItemDemo item){items.add(item); item.setOrder(this);} // helper keeps both sides
    public void removeItem(OrderItemDemo item){items.remove(item); item.setOrder(null);} // orphanRemoval
}
