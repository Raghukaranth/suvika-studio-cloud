package com.suvika.payment_service.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.suvika.payment_service.dto.OrderResponse;
import com.suvika.payment_service.dto.RazorpayOrderDto;
import com.suvika.payment_service.dto.VerifyRequest;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RazorpayService {
    private final String keyId;
    private final String keySecret;

    public RazorpayService(@Value("${razorpay.key.id}") String keyId,
                           @Value("${razorpay.key.secret}") String keySecret) {
        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    public OrderResponse createOrder(RazorpayOrderDto dto) throws RazorpayException {
        if (dto.amount() < 100) {
            throw bad("Amount must be at least 1 rupee");
        }
        JSONObject request = new JSONObject();
        request.put("amount", dto.amount());
        request.put("currency", "INR");
        request.put("receipt", "txn_" + System.currentTimeMillis());

        Order order = new RazorpayClient(keyId, keySecret).orders.create(request);
        return new OrderResponse(order.get("id").toString(), dto.amount(), "INR");
    }

    /** Razorpay signs "orderId|paymentId" with HMAC-SHA256. */
    public boolean verify(VerifyRequest r) throws GeneralSecurityException {
        if (r.orderId() == null || r.paymentId() == null || r.signature() == null) {
            return false;
        }
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal((r.orderId() + "|" + r.paymentId()).getBytes(StandardCharsets.UTF_8));
        return MessageDigest.isEqual(
                HexFormat.of().formatHex(hash).getBytes(StandardCharsets.UTF_8),
                r.signature().getBytes(StandardCharsets.UTF_8));
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
