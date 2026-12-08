package com.supershop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class OrderSale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;

    private Long customerId;

    private Integer quantity;

    @Column(precision = 19, scale = 2)
    private BigDecimal totalPrice;

    private LocalDateTime createdAt;
}
