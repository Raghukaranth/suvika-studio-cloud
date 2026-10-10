package com.suvika.payment_service.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.suvika.payment_service.dto.RazorpayOrderDto;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RazorpayService {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    public String createOrder(RazorpayOrderDto orderDto) throws Exception {
        RazorpayClient razorpay = new RazorpayClient(keyId, keySecret);

        int amountInParse = (int) (orderDto.getAmount() * 100);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInParse);
        orderRequest.put("currency", orderDto.getCurrency().toUpperCase());
        orderRequest.put("receipt", "txn_" + System.currentTimeMillis());

        Order order = razorpay.orders.create(orderRequest);

        return  order.get("id").toString();
    }
}
