package com.suvika.payment_service.controller;

import com.razorpay.RazorpayException;
import com.suvika.payment_service.dto.OrderResponse;
import com.suvika.payment_service.dto.RazorpayOrderDto;
import com.suvika.payment_service.dto.VerifyRequest;
import com.suvika.payment_service.service.RazorpayService;
import java.security.GeneralSecurityException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    private final RazorpayService razorpayService;

    public PaymentController(RazorpayService razorpayService) {
        this.razorpayService = razorpayService;
    }

    @PostMapping("/create-order")
    public OrderResponse createOrder(@RequestBody RazorpayOrderDto dto) {
        try {
            return razorpayService.createOrder(dto);
        } catch (RazorpayException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Payment provider error", e);
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Boolean>> verify(@RequestBody VerifyRequest request)
            throws GeneralSecurityException {
        boolean ok = razorpayService.verify(request);
        return ResponseEntity.status(ok ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(Map.of("verified", ok));
    }
}
