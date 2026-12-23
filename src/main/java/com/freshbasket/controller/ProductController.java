package com.freshbasket.controller;

import com.freshbasket.model.Product;
import com.freshbasket.repository.ProductRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductRepository products;

    public ProductController(ProductRepository products) {
        this.products = products;
    }

    @GetMapping
    List<Product> all() {
        return products.findAll();
    }
}
