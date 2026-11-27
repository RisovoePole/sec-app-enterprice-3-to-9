package org.example.support.lab5;
import jakarta.persistence.*;
@Entity @Table(name="lab5_customer_profiles")
public class CustomerProfileDemo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String phone;
    @OneToOne @JoinColumn(name="customer_id", unique=true) private CustomerDemo customer;
    protected CustomerProfileDemo() {}
    public CustomerProfileDemo(String phone, CustomerDemo customer) { this.phone=phone; this.customer=customer; this.customer.setProfile(this); }
    public Long getId(){return id;} public CustomerDemo getCustomer(){return customer;}
}
