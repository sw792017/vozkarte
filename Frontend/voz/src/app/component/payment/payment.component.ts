import { Component, OnInit } from '@angular/core';

import { loadStripe } from '@stripe/stripe-js'; // Stripe.js

@Component({
  selector: 'app-payment',
  templateUrl: './payment.component.html',
  styleUrls: ['./payment.component.css']
})
export class PaymentComponent implements OnInit {
  stripe: any;
  elements: any;

  constructor() { }

  ngOnInit(): void {
    // Load Stripe.js
    this.stripe = loadStripe('your-publishable-key'); // Publishable key from Stripe Dashboard
  }

  async createCheckoutSession() {
    // Call your backend to create the checkout session
    const response = await fetch('/create-checkout-session', {
      method: 'POST',
    });

    const sessionId = await response.json();
    const { error } = await this.stripe.redirectToCheckout({ sessionId });

    if (error) {
      console.error(error);
    }
  }
}