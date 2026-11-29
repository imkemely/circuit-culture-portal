package com.circuitculture.portal.order;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A placed order.
 *
 * Named CustomerOrder instead of Order because ORDER is a reserved word in SQL,
 * and a table called "order" breaks the database.
 */
@Entity
@Table(name = "customer_orders")
public class CustomerOrder {

    /** Florida default rate, the same as TAX_RATE in frontend/src/lib/pricing.js. */
    private static final BigDecimal TAX_RATE = new BigDecimal("0.07");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String orderNumber;

    private String customerName;
    private String email;
    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    private ShippingMethod shippingMethod;

    private BigDecimal subtotal;
    private BigDecimal shippingCost;
    private BigDecimal tax;
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private LocalDateTime createdAt;

    // The order owns its items: saving the order saves its items too.
    // EAGER so the items are always loaded when the order is returned as JSON.
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private List<OrderItem> items = new ArrayList<>();

    protected CustomerOrder() {
        // required by JPA
    }

    public CustomerOrder(String orderNumber, String customerName, String email, String shippingAddress,
                         ShippingMethod shippingMethod) {
        this.orderNumber = orderNumber;
        this.customerName = customerName;
        this.email = email;
        this.shippingAddress = shippingAddress;
        this.shippingMethod = shippingMethod;
        this.subtotal = BigDecimal.ZERO;
        this.shippingCost = shippingMethod.getCost();
        this.tax = BigDecimal.ZERO;
        this.total = shippingCost;
        this.status = OrderStatus.CONFIRMED;
        this.createdAt = LocalDateTime.now();
    }

    /** Adds a line to the order and keeps the subtotal, tax and total in sync. */
    public void addItem(OrderItem item) {
        items.add(item);
        subtotal = subtotal.add(item.getLineTotal());
        // Tax applies to the items only, not to shipping.
        tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        total = subtotal.add(shippingCost).add(tax);
    }

    public Long getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getEmail() {
        return email;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public ShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Read-only view, so items can only be added through addItem(). */
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
