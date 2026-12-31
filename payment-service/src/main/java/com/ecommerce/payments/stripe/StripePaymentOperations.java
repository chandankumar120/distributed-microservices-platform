package com.ecommerce.payments.stripe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.ecommerce.payments.entity.Payments;
import com.ecommerce.payments.entity.Refunds;
import com.ecommerce.payments.service.PaymentGateway;
import com.stripe.StripeClient;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionCreateParams.LineItem;

@Service("stripe")
public class StripePaymentOperations implements PaymentGateway {
    public String pay(Payments payments) {
        Session session = new Session();
        try {
            StripeClient client = new StripeClient("sk_test_...");
            SessionCreateParams.Builder builder = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl("successUrl")
                    .setCancelUrl("cancelUrl")
                    .setReturnUrl("");
            List<SessionCreateParams.LineItem> lineItems = this.createLineItems(null);
            builder.addAllLineItem(lineItems);
            session = client.v1().checkout().sessions().create(builder.build());
        } catch (Exception e) {

        }

        Map<String, Object> sessionData = new HashMap<>();
        sessionData.put("id", session.getId());

        return "";
    }

    public String refund(Refunds refunds) {
        return "";
    }

    public List<SessionCreateParams.LineItem> createLineItems(Map<String, Object> ExtraData) {
        List<SessionCreateParams.LineItem> lineItems = new ArrayList<>();
        LineItem lineItem = SessionCreateParams.LineItem.builder()
                .setQuantity(null)
                .setPriceData(
                        SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("INR")
                                .setProduct("Text")
                                .setUnitAmount(10L)
                                .build())
                .build();
        lineItems.add(lineItem);
        return lineItems;
    }
}
