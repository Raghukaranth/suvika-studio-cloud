package com.suvika.order_service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {
    public record Line(Long productId, int quantity) {}
    public record CreateOrder(List<Line> items, Address address) {}
    public record Checkout(Long id, String razorpayOrderId, long amount, String currency) {}
    public record Confirm(String paymentId, String signature) {}

    private final OrderRepository orders;
    private final ProductClient products;
    private final PaymentClient payments;
    private final Tokens tokens;

    public OrderService(OrderRepository orders, ProductClient products,
                        PaymentClient payments, Tokens tokens) {
        this.orders = orders;
        this.products = products;
        this.payments = payments;
        this.tokens = tokens;
    }

    public Checkout create(String email, CreateOrder request) {
        validate(request);
        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Line line : request.items()) {
            var product = products.findById(String.valueOf(line.productId()));
            if (!product.inStock()) {
                throw bad(product.name() + " is out of stock");
            }
            items.add(new OrderItem(product.id(), product.name(), product.price(), line.quantity()));
            total = total.add(product.price().multiply(BigDecimal.valueOf(line.quantity())));
        }

        var order = orders.save(new CustomerOrder(email, request.address(), items, total));
        var payment = payments.create(tokens.serviceHeader(),
                new PaymentClient.CreateRequest(total.movePointRight(2).longValueExact()));
        order.awaitPayment(payment.orderId());
        orders.save(order);
        return new Checkout(order.getId(), payment.orderId(), payment.amount(), payment.currency());
    }

    public CustomerOrder confirm(String email, Long id, Confirm request) {
        var order = orders.findByIdAndCustomerEmail(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (order.getStatus() == CustomerOrder.Status.PAID) {
            return order; // safe to call twice
        }
        // The Razorpay order id comes from our database, never from the browser.
        // payment-service answers 400 for a bad signature, which Feign raises as an exception.
        var result = payments.verify(tokens.serviceHeader(), new PaymentClient.VerifyRequest(
                order.getRazorpayOrderId(), request.paymentId(), request.signature()));
        if (!result.verified()) {
            throw bad("Payment could not be verified");
        }
        order.markPaid(request.paymentId());
        return orders.save(order);
    }

    public List<CustomerOrder> history(String email) {
        return orders.findByCustomerEmailOrderByIdDesc(email);
    }

    private void validate(CreateOrder request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw bad("Cart is empty");
        }
        for (Line line : request.items()) {
            if (line.productId() == null || line.quantity() < 1 || line.quantity() > 20) {
                throw bad("Invalid cart item");
            }
        }
        Address a = request.address();
        if (a == null || blank(a.name()) || blank(a.line1()) || blank(a.city()) || blank(a.state())
                || a.phone() == null || !a.phone().matches("[6-9]\\d{9}")
                || a.pincode() == null || !a.pincode().matches("[1-9]\\d{5}")) {
            throw bad("Check the delivery address");
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
