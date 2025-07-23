package com.stanica.vozkarte.controller;

import com.stanica.vozkarte.dto.ProductRequestDTO;
import com.stanica.vozkarte.dto.StripeResponse;
import com.stanica.vozkarte.service.impl.StripeServiceImpl;
import com.stripe.Stripe;
import com.stripe.model.LineItem;
import com.stripe.model.LineItemCollection;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/stripe")
public class PaymentController {
    private StripeServiceImpl stripeService;

    public PaymentController(StripeServiceImpl stripeService) {
        this.stripeService = stripeService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<StripeResponse> createCheckoutSession(@RequestBody ProductRequestDTO productRequest) throws Exception {
        StripeResponse stripeResponse = stripeService.chekoutProduct(productRequest);
        return ResponseEntity.status(HttpStatus.OK).body(stripeResponse);
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, Object>> getSessionDetails(@PathVariable String sessionId) throws Exception {
        Map<String, Object> sessionDetails = stripeService.getSessionDetails(sessionId);
        return ResponseEntity.ok(sessionDetails);
    }
}