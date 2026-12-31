/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.persistence.CascadeType
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.OneToMany
 *  jakarta.persistence.OneToOne
 *  jakarta.persistence.PrePersist
 *  jakarta.persistence.PreUpdate
 *  jakarta.persistence.Table
 */
package com.example.order.model;

import com.example.order.enums.OrderStatus;
import com.example.order.model.OrderData;
import com.example.order.model.OrderItems;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="orders")
public class Orders {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long orderId;
    @Column(nullable=false)
    private long userId;
    private Long amount;
    private BigDecimal total;
    private BigDecimal subTotal;
    @Column(length=1)
    private String status;
    @Column(nullable=false, updatable=false)
    private Long createdAt;
    @Column(nullable=false)
    private Long updatedAt;
    @OneToMany(mappedBy="orders", cascade={CascadeType.ALL}, orphanRemoval=true)
    private List<OrderItems> orderItems = new ArrayList<OrderItems>();
    @OneToOne(mappedBy="orders", cascade={CascadeType.ALL}, orphanRemoval=true)
    private OrderData orderData;

    @PrePersist
    protected void onCreate() {
        long timestamp = Instant.now().getEpochSecond();
        this.createdAt = timestamp;
        this.updatedAt = timestamp;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now().getEpochSecond();
    }

    public List<OrderItems> getOrderItems() {
        return this.orderItems;
    }

    public void setOrderItems(List<OrderItems> orderItems) {
        this.orderItems.clear();
        if (orderItems != null) {
            for (OrderItems item : orderItems) {
                item.setOrders(this);
                this.orderItems.add(item);
            }
        }
    }

    public OrderData getOrderData() {
        return this.orderData;
    }

    public void setOrderData(OrderData orderData) {
        this.orderData = orderData;
        if (orderData != null) {
            orderData.setOrders(this);
        }
    }

    public BigDecimal getSubTotal() {
        return this.subTotal;
    }

    public void setSubTotal(BigDecimal subTotal) {
        this.subTotal = subTotal;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status != null ? status.getCode() : null;
    }

    public BigDecimal getTotal() {
        return this.total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public Long getAmount() {
        return this.amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public long getUserId() {
        return this.userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getOrderId() {
        return this.orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }
}

