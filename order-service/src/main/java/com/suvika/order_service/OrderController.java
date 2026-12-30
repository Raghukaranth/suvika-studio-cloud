package com.suvika.order_service;

import com.suvika.order_service.OrderService.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/orders")
@CrossOrigin(origins = "http://localhost:3000")
public class OrderController {
    private final OrderService service;
    private final Tokens tokens;

    public OrderController(OrderService service, Tokens tokens) {
        this.service = service;
        this.tokens = tokens;
    }

    @PostMapping
    public Checkout create(@RequestHeader(value = "Authorization", defaultValue = "") String auth,
                           @RequestBody CreateOrder request) {
        return service.create(email(auth), request);
    }

    @PostMapping("/{id}/confirm")
    public CustomerOrder confirm(@RequestHeader(value = "Authorization", defaultValue = "") String auth,
                                 @PathVariable("id") Long id,
                                 @RequestBody Confirm request) {
        return service.confirm(email(auth), id, request);
    }

    @GetMapping
    public List<CustomerOrder> history(@RequestHeader(value = "Authorization", defaultValue = "") String auth) {
        return service.history(email(auth));
    }

    private String email(String header) {
        try {
            if (header.startsWith("Bearer ")) {
                return tokens.customerEmail(header.substring(7));
            }
        } catch (JwtException e) {
            // invalid or expired: fall through
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in again");
    }
}
