package com.suvika.payment_service.client;

import java.math.BigDecimal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "suvika-studio-backend")
public interface ProductClient {
    @GetMapping("/api/v1/products/{id}")
    ProductPrice findById(@PathVariable("id") String id);

    record ProductPrice(Long id, BigDecimal price, boolean inStock) {}
}
