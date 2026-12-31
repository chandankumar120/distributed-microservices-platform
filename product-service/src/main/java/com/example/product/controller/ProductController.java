/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.ConstraintViolationException
 *  jakarta.validation.Valid
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.MethodArgumentNotValidException
 *  org.springframework.web.bind.annotation.ExceptionHandler
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.PutMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.example.product.controller;

import com.example.product.model.Product;
import com.example.product.service.ProductService;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/products"})
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Page<Product> getProducts(@RequestParam Map<String, String> params, Pageable pageable) {
        return this.productService.getProducts(params, pageable);
    }

    @GetMapping(value={"/{id}"})
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Product product = this.productService.getProductById(id);
        return ResponseEntity.ok((Object)product);
    }

    @PostMapping
    public ResponseEntity<Product> addProduct(@Valid @RequestBody Product product) {
        Product savedProduct = this.productService.saveProduct(product);
        return new ResponseEntity((Object)savedProduct, (HttpStatusCode)HttpStatus.CREATED);
    }

    @PutMapping(value={"/{id}"})
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody Product product) {
        product.setId(id);
        Product updatedProduct = this.productService.updateProduct(id, product);
        return new ResponseEntity((Object)updatedProduct, (HttpStatusCode)HttpStatus.OK);
    }

    @PutMapping(value={"/{productId}/quantity"})
    public ResponseEntity<Map<String, Object>> updateProductAmount(@PathVariable Long productId, @RequestBody Product product) {
        Long updatedAmount = this.productService.updateProductAmount(productId, product);
        HashMap<String, Object> updateResponse = new HashMap<String, Object>();
        updateResponse.put("updated", true);
        updateResponse.put("amount", updatedAmount);
        updateResponse.put("message", "Product Quantity successfully updated");
        return new ResponseEntity(updateResponse, (HttpStatusCode)HttpStatus.OK);
    }

    @GetMapping(value={"/{productId}/reserveQuantity/{amount}"})
    public boolean reserveQuantity(@PathVariable Long productId, @PathVariable Long amount) {
        boolean isReserved = this.productService.reserveQuantity(productId, amount);
        return isReserved;
    }

    @GetMapping(value={"/{productId}/releaseQuantity/{amount}"})
    public ResponseEntity<Map<String, Object>> releaseQuantity(@PathVariable Long productId, @PathVariable Long amount) {
        boolean isReleased = this.productService.releaseQuantity(productId, amount);
        HashMap<String, Boolean> updateResponse = new HashMap<String, Boolean>();
        updateResponse.put("success", isReleased);
        return new ResponseEntity(updateResponse, (HttpStatusCode)HttpStatus.OK);
    }

    @ExceptionHandler(value={MethodArgumentNotValidException.class})
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        HashMap fieldErrors = new HashMap();
        ex.getBindingResult().getFieldErrors().forEach(error -> fieldErrors.put(error.getField(), error.getDefaultMessage()));
        HashMap<String, Object> response = new HashMap<String, Object>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validation Failed");
        response.put("errors", fieldErrors);
        return new ResponseEntity(response, (HttpStatusCode)HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value={ConstraintViolationException.class})
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex) {
        HashMap fieldErrors = new HashMap();
        ex.getConstraintViolations().forEach(violation -> fieldErrors.put(violation.getPropertyPath().toString(), violation.getMessage()));
        HashMap<String, Object> response = new HashMap<String, Object>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validation Failed");
        response.put("errors", fieldErrors);
        return new ResponseEntity(response, (HttpStatusCode)HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value={RuntimeException.class})
    public ResponseEntity<String> handleNotFound(RuntimeException ex) {
        return new ResponseEntity((Object)ex.getMessage(), (HttpStatusCode)HttpStatus.NOT_FOUND);
    }
}

