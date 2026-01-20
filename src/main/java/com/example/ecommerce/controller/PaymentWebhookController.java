package com.example.ecommerce.controller;

import com.example.ecommerce.service.PaymentService;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class PaymentWebhookController {
    private final PaymentService paymentService;

    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;

    @PostMapping("/payment")
    public ResponseEntity<String> handlePaymentWebhook(@RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String signature) {
        try {
            Utils.verifyWebhookSignature(payload, signature, webhookSecret);

            JSONObject jsonPayload = new JSONObject(payload);
            String event = jsonPayload.getString("event");

            if ("payment.captured".equals(event)) {
                JSONObject paymentEntity = jsonPayload.getJSONObject("payload").getJSONObject("payment")
                        .getJSONObject("entity");

                String razorpayPaymentId = paymentEntity.getString("id");
                String razorpayOrderId = paymentEntity.getString("order_id");
                String status = paymentEntity.getString("status");

                // We pass razorpayOrderId because that's what we stored in our Payment entity
                // as 'paymentId' (legacy naming)
                paymentService.processWebhook(razorpayPaymentId, status, razorpayOrderId);
            }

            return ResponseEntity.ok("Webhook processed");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature or payload");
        }
    }
}
