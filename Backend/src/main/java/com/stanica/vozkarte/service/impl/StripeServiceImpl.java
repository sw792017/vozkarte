package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.ProductRequestDTO;
import com.stanica.vozkarte.dto.StripeResponse;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.LineItem;
import com.stripe.model.LineItemCollection;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class StripeServiceImpl {

    //stripe -API
    //prima -> produstName, amount(price), quantity, currency
    //vraca -> return sessinId i url

    @Value("${Stripe.SecretKey}")
    private String secretKey;

    @Value("${Stripe.PublishableKey}")
    private String publicKey;

    @Value("${Stripe.SuccessUrl}")
    private String SuccessUrl;
    @Value("${Stripe.CancelUrl}")
    private String CancelUrl;

    public StripeResponse chekoutProduct(ProductRequestDTO productRequest) {
        Stripe.apiKey=secretKey;

        Map<String, String> metadata = new HashMap<>();
        if(productRequest.getTicketId() == null){
            throw new RuntimeException("Ticket id je null");
        }
        metadata.put("ticketId", String.valueOf(productRequest.getTicketId()));
        metadata.put("classId", String.valueOf(productRequest.getTicketClass()));


        SessionCreateParams.LineItem.PriceData.ProductData productData = SessionCreateParams.LineItem.PriceData.ProductData.builder()
                .setName(productRequest.getName())
                .build();
        SessionCreateParams.LineItem.PriceData priceData = SessionCreateParams.LineItem.PriceData.builder()
                .setCurrency(productRequest.getCurrency() == null ? "RSD" : productRequest.getCurrency())
                .setUnitAmount(productRequest.getAmount()*100)//posto prima u centima, cak i za dinare
                .setProductData(productData)
                .build();
        SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder()
                .setQuantity(productRequest.getQuantity() == null ? 1L : productRequest.getQuantity())
                .setPriceData(priceData)
                .build();
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setCustomerEmail(productRequest.getEmail()==null?"default@email.com":productRequest.getEmail())
                .putAllMetadata(metadata)
                .setSuccessUrl(SuccessUrl)
                .setCancelUrl(CancelUrl)
                .addLineItem(lineItem)
                .build();

        Session session = null;

        try {
            session = Session.create(params);
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }

        return StripeResponse.builder()
                .status("USPEH")
                .message("Uspesno ste kupili kartu")
                .sessionId(session.getId())
                .sessionUrl(session.getUrl())
                .build();
    }

    public Map<String, Object> getSessionDetails(String sessionId) throws StripeException {
        Stripe.apiKey=secretKey;

        Session session = Session.retrieve(sessionId);
        LineItemCollection lineItems = session.listLineItems();

        // Pretpostavimo da je samo jedan proizvod u listi
        LineItem item = lineItems.getData().get(0);

        Map<String, Object> response = new HashMap<>();
        response.put("amount_total", session.getAmountTotal());
        response.put("currency", session.getCurrency());
        response.put("name", item.getDescription());
        response.put("quantity", item.getQuantity());
        response.put("price", item.getPrice());
        response.put("ticketId", session.getMetadata().get("ticketId"));
        response.put("classId", session.getMetadata().get("classId"));

        return response;
    }

}
