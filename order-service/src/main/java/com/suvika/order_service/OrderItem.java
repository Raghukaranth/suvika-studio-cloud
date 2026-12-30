package com.suvika.order_service;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

/** Name and price are copied, so later catalog changes don't alter old orders. */
@Embeddable
public record OrderItem(Long productId, String name, BigDecimal unitPrice, int quantity) {}
