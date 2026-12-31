package com.ecommerce.payments.service;

import com.ecommerce.payments.dto.GatewayResponseDTO;
import com.ecommerce.payments.entity.Payments;
import com.ecommerce.payments.entity.Refunds;

public interface PaymentGateway {
    public GatewayResponseDTO pay(Payments payments);

    public String refund(Refunds refunds);

    public GatewayResponseDTO getExistingPaymentData(Payments payments);
}
