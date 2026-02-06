package com.rajat.vidal.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private static final Map<Long, Map<String, Object>> STORE = new ConcurrentHashMap<>();

    @PostMapping
    public ResponseEntity<?> createPayment(@RequestBody Map<String, Object> payload) {

        if (!payload.containsKey("paymentId")
                || !payload.containsKey("empId")
                || !payload.containsKey("amount")
                || !payload.containsKey("paymentTime")) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Missing required fields. Required: paymentId, empId, amount, paymentTime");
        }

        Long paymentId = Long.valueOf(payload.get("paymentId").toString());

        if (STORE.containsKey(paymentId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Payment with paymentId " + paymentId + " already exists");
        }

        LocalDateTime paymentTime;
        try {
            paymentTime = LocalDateTime.parse(payload.get("paymentTime").toString());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid paymentTime format. Expected yyyy-MM-ddTHH:mm:ss");
        }

        Map<String, Object> payment = new LinkedHashMap<>();
        payment.put("paymentId", paymentId);
        payment.put("empId", payload.get("empId"));
        payment.put("amount", payload.get("amount"));
        payment.put("paymentTime", paymentTime.toString());
        payment.put("status", "created");

        STORE.put(paymentId, payment);

        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listPayments() {
        return ResponseEntity.ok(new ArrayList<>(STORE.values()));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<?> getPayment(@PathVariable Long paymentId) {

        Map<String, Object> payment = STORE.get(paymentId);

        if (payment == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Payment not found with paymentId " + paymentId);
        }

        return ResponseEntity.ok(payment);
    }
}