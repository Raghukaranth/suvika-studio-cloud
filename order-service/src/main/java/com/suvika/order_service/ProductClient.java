package com.suvika.order_service;

import java.math.BigDecimal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "suvika-studio-backend")
public interface ProductClient {
    @GetMapping("/api/v1/products/{id}")
    Product findById(@PathVariable("id") String id);

    record Product(Long id, String name, BigDecimal price, boolean inStock) {}
}
