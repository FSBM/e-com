package com.example.ecommerce.service;

import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.PaymentRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderService orderService;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    private RazorpayClient razorpayClient;

    @PostConstruct
    public void init() throws RazorpayException {
        this.razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
    }

    public Payment createPayment(String orderId, Double amount) {
        try {
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amount * 100);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "txn_" + UUID.randomUUID().toString().substring(0, 10));

            com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderRequest);

            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setAmount(amount);
            payment.setStatus("PENDING");
            payment.setPaymentId(razorpayOrder.get("id"));
            payment.setCreatedAt(Instant.now());

            return paymentRepository.save(payment);

        } catch (RazorpayException e) {
            throw new RuntimeException("Error creating Razorpay order", e);
        }
    }

    public void processWebhook(String paymentId, String status, String orderId) {
        Payment payment = paymentRepository.findAll().stream()
                .filter(p -> p.getPaymentId().equals(orderId))
                .findFirst()
                .orElse(null);

        if (payment == null) {
            System.err.println("Payment not found for Razorpay Order ID: " + orderId);
            return;
        }

        if ("captured".equals(status)) {
            payment.setStatus("SUCCESS");
            paymentRepository.save(payment);
            orderService.updateStatus(payment.getOrderId(), "PAID");
        } else {
            payment.setStatus("FAILED");
            paymentRepository.save(payment);
            orderService.updateStatus(payment.getOrderId(), "PAYMENT_FAILED");
        }
    }
}
