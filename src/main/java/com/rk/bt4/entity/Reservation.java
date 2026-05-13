package com.rk.bt4.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;

    private int quantity;

    private String status;

    private LocalDateTime expiredAt;

    public Reservation() {
    }

    public Reservation(Long productId, int quantity, String status, LocalDateTime expiredAt) {
        this.productId = productId;
        this.quantity = quantity;
        this.status = status;
        this.expiredAt = expiredAt;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getExpiredAt() {
        return expiredAt;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}