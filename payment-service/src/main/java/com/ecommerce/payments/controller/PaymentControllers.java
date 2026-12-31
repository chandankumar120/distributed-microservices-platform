package com.ecommerce.payments.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.payments.config.ProcessorFieldDefinition;
import com.ecommerce.payments.dto.PaymentRequestDTO;
import com.ecommerce.payments.dto.PaymentResponseDTO;
import com.ecommerce.payments.entity.PaymentProcessors;
import com.ecommerce.payments.entity.Payments;
import com.ecommerce.payments.service.PaymentMethodOperations;
import com.ecommerce.payments.service.PaymentOperations;

@RestController
@RequestMapping("api/payments")
public class PaymentControllers {
    private final PaymentMethodOperations operations;
    private final PaymentOperations paymentOperations;

    public PaymentControllers(PaymentMethodOperations operations, PaymentOperations paymentOperations) {
        this.operations = operations;
        this.paymentOperations = paymentOperations;
    }

    @GetMapping("/list")
    public Page<PaymentResponseDTO> listPaymentMethods(Pageable pageable, Map<String, String> params) {
        return operations.listPaymentMethods(pageable, params);
    }

    @GetMapping("/processors")
    public Page<PaymentProcessors> listPaymentProcessors(@RequestParam(required = false) String processor,
            Pageable page) {
        return operations.listPaymentProcessors(processor, page);
    }

    @GetMapping("/processor/{processorId}/fields")
    public List<ProcessorFieldDefinition> listProcessorFields(@PathVariable Long processorId) {
        return operations.listProcessorFields(processorId);
    }

    @PostMapping("/save")
    public Map<String, Object> savePaymentMethod(@RequestBody PaymentRequestDTO params) {
        Long id = operations.savePaymentMethod(params);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", id);
        response.put("message", "Payment gateway successfully created.");
        return response;
    }

    @PostMapping("/update/{paymentId}")
    public Map<String, Object> updatePaymentMethod(@PathVariable Long paymentId,
            @RequestBody PaymentRequestDTO params) {
        Long id = operations.updatePaymentMethod(paymentId, params);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", id);
        response.put("message", "Payment gateway successfully created.");
        return response;
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Boolean isDeleted = operations.deletePaymentMethod(id);
        if (isDeleted) {
            return ResponseEntity.ok("Deleted successfully");
        }
        return ResponseEntity.ok("Deletion failed.");
    }

    @PostMapping("/create")
    public String createPayment(@RequestBody Payments paymentData, @RequestHeader String idempotencyKey) {
        paymentOperations.createPayment(paymentData, idempotencyKey);
        
        return "entity";
    }
    
}
