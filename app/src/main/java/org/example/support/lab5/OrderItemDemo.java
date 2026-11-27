package org.example.support.lab5;
import jakarta.persistence.*;
@Entity @Table(name="lab5_order_items")
public class OrderItemDemo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String product; private int qty;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="order_id") private OrderDemo order;
    protected OrderItemDemo() {}
    public OrderItemDemo(String product,int qty){this.product=product;this.qty=qty;}
    public Long getId(){return id;} public OrderDemo getOrder(){return order;} public void setOrder(OrderDemo order){this.order=order;}
    public String getProduct(){return product;}
}
