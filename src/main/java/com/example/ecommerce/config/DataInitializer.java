package com.example.ecommerce.config;

import com.example.ecommerce.entity.Cart;
import com.example.ecommerce.entity.Category;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.entity.enums.Role;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.seed-data", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, CartRepository cartRepository,
                           CategoryRepository categoryRepository, ProductRepository productRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedCatalog();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail("admin@example.com")) {
            User admin = new User();
            admin.setFirstName("System");
            admin.setLastName("Admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.ADMIN);
            admin.setPhone("1234567890");
            admin.setAddress("Admin Office");
            userRepository.save(admin);

            Cart adminCart = new Cart();
            adminCart.setUser(admin);
            cartRepository.save(adminCart);
        }

        if (!userRepository.existsByEmail("customer@example.com")) {
            User customer = new User();
            customer.setFirstName("Sample");
            customer.setLastName("Customer");
            customer.setEmail("customer@example.com");
            customer.setPassword(passwordEncoder.encode("Customer@123"));
            customer.setRole(Role.CUSTOMER);
            customer.setPhone("9876543210");
            customer.setAddress("Customer Address");
            userRepository.save(customer);

            Cart customerCart = new Cart();
            customerCart.setUser(customer);
            cartRepository.save(customerCart);
        }
    }

    private void seedCatalog() {
        if (categoryRepository.count() > 0 || productRepository.count() > 0) {
            return;
        }

        Category electronics = new Category();
        electronics.setName("Electronics");
        electronics.setDescription("Smart gadgets and accessories");

        Category fashion = new Category();
        fashion.setName("Fashion");
        fashion.setDescription("Clothing and wearable products");

        categoryRepository.saveAll(List.of(electronics, fashion));

        Product laptop = new Product();
        laptop.setSku("ELEC-1001");
        laptop.setName("Gaming Laptop");
        laptop.setDescription("16GB RAM, 1TB SSD, RTX graphics");
        laptop.setPrice(new BigDecimal("1299.99"));
        laptop.setStockQuantity(15);
        laptop.setImageUrl("https://example.com/images/laptop.png");
        laptop.setCategory(electronics);

        Product headphones = new Product();
        headphones.setSku("ELEC-1002");
        headphones.setName("Wireless Headphones");
        headphones.setDescription("Noise-cancelling over-ear headphones");
        headphones.setPrice(new BigDecimal("199.99"));
        headphones.setStockQuantity(30);
        headphones.setImageUrl("https://example.com/images/headphones.png");
        headphones.setCategory(electronics);

        Product jacket = new Product();
        jacket.setSku("FASH-2001");
        jacket.setName("Winter Jacket");
        jacket.setDescription("Insulated and waterproof jacket");
        jacket.setPrice(new BigDecimal("149.50"));
        jacket.setStockQuantity(20);
        jacket.setImageUrl("https://example.com/images/jacket.png");
        jacket.setCategory(fashion);

        productRepository.saveAll(List.of(laptop, headphones, jacket));
    }
}
