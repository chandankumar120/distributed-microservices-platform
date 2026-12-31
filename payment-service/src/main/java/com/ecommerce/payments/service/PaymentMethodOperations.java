package com.ecommerce.payments.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ecommerce.payments.config.ProcessorFieldDefinition;
import com.ecommerce.payments.dto.PaymentRequestDTO;
import com.ecommerce.payments.dto.PaymentResponseDTO;
import com.ecommerce.payments.entity.PaymentMethods;
import com.ecommerce.payments.entity.PaymentProcessors;
import com.ecommerce.payments.repo.PaymentMethodRepo;
import com.ecommerce.payments.repo.PaymentProcessorRepo;
import com.ecommerce.payments.utility.PaymentMethodSpecification;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
public class PaymentMethodOperations {
    private final Map<String, PaymentProcessorParams> paymentProcessor;
    private final ObjectMapper objectMapper;
    private final PaymentMethodRepo paymentGatewayRepo;
    private final PaymentProcessorRepo paymentProcessorRepo;

    public PaymentMethodOperations(
            Map<String, PaymentProcessorParams> paymentProcessor,
            ObjectMapper objectMapper,
            PaymentMethodRepo paymentGatewayRepo,
            PaymentProcessorRepo paymentProcessorRepo) {
        this.paymentProcessor = paymentProcessor;
        this.objectMapper = objectMapper;
        this.paymentGatewayRepo = paymentGatewayRepo;
        this.paymentProcessorRepo = paymentProcessorRepo;
    }

    public List<ProcessorFieldDefinition> listProcessorFields(Long processorId) {
        PaymentProcessors paymentProcessors = paymentProcessorRepo.getReferenceById(processorId);
        String processor = paymentProcessors.getProcessorService();
        PaymentProcessorParams gateway = paymentProcessor.get(processor + "Processor");
        if (gateway == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Payment processor not found: " + processor);
        }
        List<ProcessorFieldDefinition> fields = gateway.getConfigFields();
        return fields;
    }

    public Page<PaymentResponseDTO> listPaymentMethods(
            Pageable pageable,
            Map<String, String> params) {

        Specification<PaymentMethods> specification = PaymentMethodSpecification.paymentGateway(params);

        Page<PaymentMethods> paymentGateways = paymentGatewayRepo.findBy(
                specification,
                query -> query.as(PaymentMethods.class).page(pageable));

        return paymentGateways.map(payment -> {

            PaymentResponseDTO dto = new PaymentResponseDTO();

            dto.setId(payment.getId());
            dto.setPaymentName(payment.getPaymentName());
            dto.setStatus(payment.getStatus().toString());
            dto.setProcessorId(payment.getProcessorId());

            Map<String, Object> processorParams = objectMapper.readValue(
                    payment.getProcessorParams(),
                    new TypeReference<Map<String, Object>>() {
                    });

            dto.setProcessorParams(processorParams);

            return dto;
        });
    }

    public Long savePaymentMethod(PaymentRequestDTO params) {
        PaymentProcessors paymentProcessors = paymentProcessorRepo.getReferenceById(params.getProcessorId());
        String processor = paymentProcessors.getProcessorService();
        Map<String, Object> processorParams = params.getProcessorParams();
        Long id = 0L;
        if (this.validateProcessorParams(processor, processorParams)) {
            PaymentMethods paymentGateways = new PaymentMethods();
            if (params.getPaymentId() != null && params.getPaymentId() > 0) {
                paymentGateways.setId(params.getPaymentId());
            }
            paymentGateways.setPaymentName(params.getPaymentName());
            paymentGateways.setProcessorId(params.getProcessorId());
            paymentGateways.setProcessorParams(
                    objectMapper.writeValueAsString(params.getProcessorParams()));

            PaymentMethods paymentGateway = paymentGatewayRepo.save(paymentGateways);
            id = paymentGateway.getId();
        }
        return id;
    }

    public Long updatePaymentMethod(Long id, PaymentRequestDTO params) {
        params.setPaymentId(id);
        Long paymentId = this.savePaymentMethod(params);
        return paymentId;
    }

    private boolean validateProcessorParams(String processor, Map<String, Object> processorParams) {
        if (processorParams == null) {
            processorParams = Collections.emptyMap();
        }

        PaymentProcessorParams paymentService = paymentProcessor.get(processor + "Processor");

        if (paymentService == null) {
            return true;
        }

        List<ProcessorFieldDefinition> fields = paymentService.getConfigFields();

        for (ProcessorFieldDefinition field : fields) {
            Object value = processorParams.get(field.getKey());
            if (field.isRequired() &&
                    (value == null || value.toString().trim().isEmpty())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        field.getKey() + " field is required");
            }
        }
        return true;
    }

    public Page<PaymentProcessors> listPaymentProcessors(String q, Pageable pageable) {
        Page<PaymentProcessors> processors = paymentProcessorRepo.getProcessors(q, pageable);
        return processors;
    }

    public Boolean deletePaymentMethod(Long id) {
        if (!paymentGatewayRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment gateway not found");
        }
        paymentGatewayRepo.deleteById(id);
        return true;
    }
}
