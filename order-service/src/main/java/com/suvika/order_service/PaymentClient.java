package com.suvika.order_service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "payment-service")
public interface PaymentClient {
    @PostMapping("/api/payment/create-order")
    PaymentOrder create(@RequestHeader("Authorization") String auth, @RequestBody CreateRequest request);

    @PostMapping("/api/payment/verify")
    Verification verify(@RequestHeader("Authorization") String auth, @RequestBody VerifyRequest request);

    record CreateRequest(long amount) {}
    record PaymentOrder(String orderId, long amount, String currency) {}
    record VerifyRequest(String orderId, String paymentId, String signature) {}
    record Verification(boolean verified) {}
}
