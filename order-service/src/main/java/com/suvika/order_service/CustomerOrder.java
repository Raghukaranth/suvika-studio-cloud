package com.suvika.order_service;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {
    public enum Status { CREATED, PAID }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.CREATED;

    @Column(nullable = false)
    private BigDecimal total;

    @Column(unique = true)
    private String razorpayOrderId;

    private String razorpayPaymentId;

    @Embedded
    private Address address;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_items")
    @OrderColumn(name = "position")
    private List<OrderItem> items = new ArrayList<>();

    private Instant createdAt = Instant.now();

    protected CustomerOrder() {}

    public CustomerOrder(String customerEmail, Address address, List<OrderItem> items, BigDecimal total) {
        this.customerEmail = customerEmail;
        this.address = address;
        this.items = new ArrayList<>(items);
        this.total = total;
    }

    public void awaitPayment(String razorpayOrderId) {
        this.razorpayOrderId = razorpayOrderId;
    }

    public void markPaid(String paymentId) {
        this.razorpayPaymentId = paymentId;
        this.status = Status.PAID;
    }

    public Long getId() { return id; }
    public String getCustomerEmail() { return customerEmail; }
    public Status getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public Address getAddress() { return address; }
    public List<OrderItem> getItems() { return items; }
    public Instant getCreatedAt() { return createdAt; }
}
