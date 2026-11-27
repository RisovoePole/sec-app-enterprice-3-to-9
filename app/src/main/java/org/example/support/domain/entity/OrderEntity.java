package org.example.support.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "orders")
public class OrderEntity {
    @Id
    private Long id;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Column(nullable = false)
    private String product;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private BigDecimal total;

    @Column(nullable = false)
    private String status;

    protected OrderEntity() {}

    public OrderEntity(Long id, String customerEmail, String product, int quantity, BigDecimal total, String status) {
        this.id = id;
        this.customerEmail = customerEmail;
        this.product = product;
        this.quantity = quantity;
        this.total = total;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getCustomerEmail() { return customerEmail; }
    public String getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public BigDecimal getTotal() { return total; }
    public String getStatus() { return status; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public void setStatus(String status) { this.status = status; }
}
