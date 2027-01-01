package com.ecommerce.product.repository;

import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerce.product.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    public Page<Product> findByStatusAndPriceLessThanEqual(Character var1, BigDecimal var2, Pageable var3);

    @Modifying
    @Query("""
            UPDATE Product p SET p.quantity = :amount  WHERE p.id = :productId
            """)
    public Long updateProductAmount(@Param(value = "productId") Long productId, @Param(value = "amount") Long amount);

    @Modifying
    @Query("""
            UPDATE Product p SET p.quantity = p.quantity - :amount WHERE p.id = :productId AND p.quantity >= :amount
            """)
    public int reserveQuantity(@Param(value = "productId") Long productId, @Param(value = "amount") Long amount);

    @Modifying
    @Query("""
            UPDATE Product p SET p.quantity = p.quantity + :amount WHERE p.id = :productId
            """)
    public int releaseQuantity(@Param(value = "productId") Long productId, @Param(value = "amount") Long amount);

    // @Query(value = "SELECT p.quantity FROM Product p WHERE p.id = :productId")
    // public Long findQuantityById(@Param(value = "productId") Long var1);

    // Integer findQuantityById(Long id);
}
