package com.ecommerce.product.controller;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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

import com.ecommerce.product.model.Product;
import com.ecommerce.product.service.ProductService;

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
        return new ResponseEntity<>(product, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Product> addProduct(@Valid @RequestBody Product product) {
        Product savedProduct = this.productService.saveProduct(product);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    @PutMapping(value={"/{id}"})
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody Product product) {
        product.setId(id);
        Product updatedProduct = this.productService.updateProduct(id, product);
        return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
    }

    @PutMapping(value={"/{productId}/quantity"})
    public ResponseEntity<Map<String, Object>> updateProductAmount(@PathVariable Long productId, @RequestBody Product product) {
        Long updatedAmount = this.productService.updateProductAmount(productId, product);
        HashMap<String, Object> updateResponse = new HashMap<String, Object>();
        updateResponse.put("updated", true);
        updateResponse.put("amount", updatedAmount);
        updateResponse.put("message", "Product Quantity successfully updated");
        return new ResponseEntity<>(updateResponse, HttpStatus.OK);
    }

    @GetMapping(value={"/{productId}/reserveQuantity/{amount}"})
    public boolean reserveQuantity(@PathVariable Long productId, @PathVariable Long amount) {
        boolean isReserved = this.productService.reserveQuantity(productId, amount);
        return isReserved;
    }

    @GetMapping(value={"/{productId}/releaseQuantity/{amount}"})
    public ResponseEntity<Map<String, Boolean>> releaseQuantity(@PathVariable Long productId, @PathVariable Long amount) {
        boolean isReleased = this.productService.releaseQuantity(productId, amount);
        Map<String, Boolean> updateResponse = new HashMap<>();
        updateResponse.put("success", isReleased);
        return new ResponseEntity<>(updateResponse, HttpStatus.OK);
    }

    @ExceptionHandler(value={MethodArgumentNotValidException.class})
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> fieldErrors.put(error.getField(), error.getDefaultMessage()));
        HashMap<String, Object> response = new HashMap<String, Object>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validation Failed");
        response.put("errors", fieldErrors);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value={ConstraintViolationException.class})
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getConstraintViolations().forEach(violation -> fieldErrors.put(violation.getPropertyPath().toString(), violation.getMessage()));
        HashMap<String, Object> response = new HashMap<String, Object>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Validation Failed");
        response.put("errors", fieldErrors);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value={RuntimeException.class})
    public ResponseEntity<String> handleNotFound(RuntimeException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }
}

