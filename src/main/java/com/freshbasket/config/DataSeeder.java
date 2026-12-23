package com.freshbasket.config;

import com.freshbasket.dto.RegisterRequest;
import com.freshbasket.model.Product;
import com.freshbasket.model.Role;
import com.freshbasket.repository.*;
import com.freshbasket.service.AuthService;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** Loads the product catalogue and starter accounts on first start. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final ProductRepository products;
    private final UserRepository users;
    private final AuthService auth;

    public DataSeeder(ProductRepository products, UserRepository users, AuthService auth) {
        this.products = products;
        this.users = users;
        this.auth = auth;
    }

    @Override
    public void run(String... args) throws IOException {
        if (products.count() == 0) {
            seedProducts();
        }
        seedUser("Customer", "customer@freshbasket.in", Role.CUSTOMER);
        seedUser("Seller", "seller@freshbasket.in", Role.SELLER);
        seedUser("Delivery Partner", "delivery@freshbasket.in", Role.DELIVERY);
        seedUser("Admin", "admin@freshbasket.in", Role.ADMIN);
    }

    private void seedUser(String name, String email, Role role) {
        if (users.existsById(email)) {
            return;
        }
        auth.register(new RegisterRequest(name, email, "Fresh@123"));
        users.findById(email).ifPresent(user -> {
            user.setRole(role);
            users.save(user);
        });
    }

    private void seedProducts() throws IOException {
        InputStream in = new ClassPathResource("products.csv").getInputStream();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            products.saveAll(reader.lines().map(DataSeeder::parse).toList());
        }
    }

    private static Product parse(String row) {
        String[] f = row.split(",");
        return new Product(Long.valueOf(f[0]), f[1], f[2], Integer.parseInt(f[3]), f[4], f[5]);
    }
}
