package com.example.inventory.repo;

import com.example.inventory.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySku(String sku);
    List<Product> findByActiveTrue();
    List<Product> findByActiveTrueAndQuantityLessThan(int quantity);
}
