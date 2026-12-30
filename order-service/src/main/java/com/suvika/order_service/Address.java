package com.suvika.order_service;

import jakarta.persistence.Embeddable;

@Embeddable
public record Address(String name, String phone, String line1, String line2,
                      String city, String state, String pincode) {}
