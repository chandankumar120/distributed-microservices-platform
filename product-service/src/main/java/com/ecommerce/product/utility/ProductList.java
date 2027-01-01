package com.ecommerce.product.utility;

import java.math.BigDecimal;

public interface ProductList {
    Long getId();

    Long getQuantity();

    BigDecimal getPrice();

    Character getStatus();
    
}
