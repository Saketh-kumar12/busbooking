package com.tripnest.controller;

import com.tripnest.service.RazorpayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhooks/razorpay")
public class RazorpayWebhookController {

    private final RazorpayService razorpayService;

    public RazorpayWebhookController(RazorpayService razorpayService) {
        this.razorpayService = razorpayService;
    }

    @PostMapping
    public ResponseEntity<String> receive(
            @RequestHeader("X-Razorpay-Signature") String signature,
            @RequestBody String rawBody) {
        razorpayService.handleWebhook(rawBody, signature);
        return ResponseEntity.ok("OK");
    }
}
