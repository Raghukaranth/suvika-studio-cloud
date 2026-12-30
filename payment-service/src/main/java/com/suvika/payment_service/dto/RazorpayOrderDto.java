package com.suvika.payment_service.dto;

/** amount is in paise and comes from order-service, never from the browser. */
public record RazorpayOrderDto(long amount) {}
