package org.example.support.lab5;
import jakarta.persistence.*;
import java.util.*;
@Entity @Table(name="lab5_customers")
public class CustomerDemo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String name;
    @Embedded private Address address;
    @OneToMany(mappedBy="customer") private List<OrderDemo> orders = new ArrayList<>();
    @OneToOne(mappedBy="customer", cascade=CascadeType.ALL, orphanRemoval=true) private CustomerProfileDemo profile;
    protected CustomerDemo() {}
    public CustomerDemo(String name, Address address){this.name=name; this.address=address;}
    public Long getId(){return id;} public String getName(){return name;} public Address getAddress(){return address;}
    public List<OrderDemo> getOrders(){return orders;} public CustomerProfileDemo getProfile(){return profile;}
    public void setProfile(CustomerProfileDemo profile){this.profile=profile;}
}
