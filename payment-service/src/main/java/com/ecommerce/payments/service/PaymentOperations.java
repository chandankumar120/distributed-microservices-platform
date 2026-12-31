package com.ecommerce.payments.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ecommerce.payments.dto.GatewayResponseDTO;
import com.ecommerce.payments.entity.Payments;
import com.ecommerce.payments.enums.PaymentStatus;
import com.ecommerce.payments.repo.PaymentMethodRepo;
import com.ecommerce.payments.repo.PaymentProcessorRepo;
import com.ecommerce.payments.repo.PaymentRepo;
import com.ecommerce.payments.utility.GetProcessorByPaymentId;

import tools.jackson.databind.ObjectMapper;

@Service
public class PaymentOperations {

    private final Map<String, PaymentGateway> paymentGateway;
    private final PaymentRepo paymentRepo;
    private final PaymentMethodRepo paymentMethodRepo;
    private final PaymentProcessorRepo paymentProcessorRepo;
    private final GetProcessorByPaymentId getProcessorByPaymentId;
    private final ObjectMapper objectMapper;

    public PaymentOperations(PaymentRepo paymentRepo,
            Map<String, PaymentGateway> paymentGateway,
            PaymentMethodRepo paymentMethodRepo,
            PaymentProcessorRepo paymentProcessorRepo, GetProcessorByPaymentId getProcessorByPaymentId,
            ObjectMapper objectMapper) {
        this.paymentRepo = paymentRepo;
        this.paymentGateway = paymentGateway;
        this.paymentMethodRepo = paymentMethodRepo;
        this.paymentProcessorRepo = paymentProcessorRepo;
        this.getProcessorByPaymentId = getProcessorByPaymentId;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> createPayment(Payments paymentData, String idempotencyKey) {

        Map<String, Object> paymentResponse = new LinkedHashMap<>();

        Long paymentId = paymentData.getPaymentId();
        Optional<Payments> payment = paymentRepo.findByPaymentIdAndIdempotencyKey(paymentId,
                idempotencyKey);

        String processor = getProcessorByPaymentId.getProcessor(paymentId);
        PaymentGateway pGateway = paymentGateway.get(processor);
        if (pGateway == null) {
            return paymentResponse;
        }

        GatewayResponseDTO gatewayResponseDTO = new GatewayResponseDTO();

        if (payment.isPresent()) {
            Payments existingPaymentData = payment.get();
            gatewayResponseDTO = pGateway.getExistingPaymentData(existingPaymentData);
            PaymentStatus status = gatewayResponseDTO.getStatus();

            existingPaymentData.setStatus(status);
            existingPaymentData
                    .setGatewayPaymentId(gatewayResponseDTO.getSaveResponse().get("gatewayPaymentId").toString());
            existingPaymentData
                    .setGatewayResponse(objectMapper.writeValueAsString(gatewayResponseDTO.getSaveResponse()));

            paymentRepo.save(existingPaymentData);
            return gatewayResponseDTO.getClientResponse();
        }

        paymentData.setStatus(PaymentStatus.I);
        paymentData.setIdempotencyKey(idempotencyKey);
        paymentData.setExtra(objectMapper.writeValueAsString(paymentData));
        Payments savedPaymentData = paymentRepo.save(paymentData);

        gatewayResponseDTO = pGateway.pay(paymentData);
        PaymentStatus gatewayPaymentStatus = gatewayResponseDTO.getStatus();
        savedPaymentData.setStatus(gatewayPaymentStatus);
        savedPaymentData.setGatewayResponse(objectMapper.writeValueAsString(gatewayResponseDTO.getSaveResponse()));
        savedPaymentData.setGatewayPaymentId(gatewayResponseDTO.getSaveResponse().get("gatewayPaymentId").toString());
        paymentRepo.save(savedPaymentData);

        return gatewayResponseDTO.getClientResponse();
    }
}
