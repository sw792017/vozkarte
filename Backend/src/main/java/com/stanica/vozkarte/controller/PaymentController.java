package com.stanica.vozkarte.controller;

import com.stanica.vozkarte.dto.ProductRequestDTO;
import com.stanica.vozkarte.dto.StripeResponse;
import com.stanica.vozkarte.service.impl.StripeServiceImpl;
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/create-checkout-session")
public class PaymentController {

    private StripeServiceImpl stripeService;
    public PaymentController(StripeServiceImpl stripeService) {
        this.stripeService = stripeService;
    }

    @PostMapping("checkout")
    public ResponseEntity<StripeResponse> createCheckoutSession(@RequestBody ProductRequestDTO productRequest) throws Exception {
        StripeResponse stripeResponse = stripeService.chekoutProduct(productRequest);
        return ResponseEntity.status(HttpStatus.OK).body(stripeResponse);
    }
}