package com.example.inventory.controller;

import com.example.inventory.model.Product;
import com.example.inventory.repo.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductRepository products;

    public ProductController(ProductRepository products) { this.products = products; }

    @GetMapping
    public List<Product> list() { return products.findByActiveTrue(); }

    @GetMapping("/low-stock")
    public List<Product> lowStock(@RequestParam(defaultValue = "10") int threshold) {
        return products.findByActiveTrueAndQuantityLessThan(threshold);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) { return findProduct(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@RequestBody Product product) {
        if (product.sku == null || product.name == null || product.price == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sku, name, and price are required");
        if (products.existsBySku(product.sku))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SKU already exists");
        if (product.quantity < 0 || product.price.signum() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "price and quantity cannot be negative");
        product.active = true;
        return products.save(product);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product changes) {
        Product product = findProduct(id);
        product.name = changes.name;
        product.description = changes.description;
        product.price = changes.price;
        product.quantity = changes.quantity;
        return products.save(product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        Product product = findProduct(id);
        product.active = false;
        products.save(product);
    }

    @PatchMapping("/{id}/stock")
    public Product adjustStock(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Product product = findProduct(id);
        int adjustment = body.getOrDefault("adjustment", 0);
        if (product.quantity + adjustment < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stock cannot go below zero");
        product.quantity += adjustment;
        return products.save(product);
    }

    private Product findProduct(Long id) {
        return products.findById(id).filter(p -> p.active)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "product not found"));
    }
}
