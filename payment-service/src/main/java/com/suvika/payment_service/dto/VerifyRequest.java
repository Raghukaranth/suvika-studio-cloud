package com.suvika.payment_service.dto;

public record VerifyRequest(String orderId, String paymentId, String signature) {}
