package com.suvika.payment_service.dto;

/** amount is in paise. */
public record OrderResponse(String orderId, long amount, String currency) {}
