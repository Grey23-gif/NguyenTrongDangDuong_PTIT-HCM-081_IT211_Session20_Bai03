package com.example.bt3;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.bt3.entity.AppUser;
import com.example.bt3.entity.OrderItem;
import com.example.bt3.entity.OrderStatus;
import com.example.bt3.entity.Product;
import com.example.bt3.entity.PurchaseOrder;
import com.example.bt3.repository.AppUserRepository;
import com.example.bt3.repository.ProductRepository;
import com.example.bt3.repository.PurchaseOrderRepository;

@SpringBootApplication
public class Bt3Application {
    public static void main(String[] args) {
        SpringApplication.run(Bt3Application.class, args);
    }

    @Bean
    CommandLineRunner seedData(AppUserRepository appUserRepository,
                               PasswordEncoder passwordEncoder,
                               ProductRepository productRepository,
                               PurchaseOrderRepository purchaseOrderRepository) {
        return args -> {
            if (appUserRepository.count() == 0) {
                AppUser user = appUserRepository.save(AppUser.builder()
                        .username("warehouse")
                        .password(passwordEncoder.encode("123456"))
                        .email("warehouse@example.com")
                        .build());

                Product keyboard = productRepository.save(Product.builder().name("Bàn phím cơ").price(BigDecimal.valueOf(1200000)).build());
                Product mouse = productRepository.save(Product.builder().name("Chuột gaming").price(BigDecimal.valueOf(650000)).build());
                Product headset = productRepository.save(Product.builder().name("Tai nghe studio").price(BigDecimal.valueOf(2100000)).build());

                PurchaseOrder completed1 = PurchaseOrder.builder()
                        .orderDate(LocalDate.now().minusDays(10))
                        .status(OrderStatus.COMPLETED)
                        .user(user)
                        .build();
                completed1.setItems(List.of(
                        OrderItem.builder().order(completed1).product(keyboard).quantity(1).unitPrice(BigDecimal.valueOf(1200000)).build(),
                        OrderItem.builder().order(completed1).product(mouse).quantity(2).unitPrice(BigDecimal.valueOf(650000)).build()
                ));

                PurchaseOrder completed2 = PurchaseOrder.builder()
                        .orderDate(LocalDate.now().minusDays(4))
                        .status(OrderStatus.COMPLETED)
                        .user(user)
                        .build();
                completed2.setItems(List.of(
                        OrderItem.builder().order(completed2).product(headset).quantity(1).unitPrice(BigDecimal.valueOf(2100000)).build(),
                        OrderItem.builder().order(completed2).product(mouse).quantity(1).unitPrice(BigDecimal.valueOf(650000)).build()
                ));

                PurchaseOrder canceled = PurchaseOrder.builder()
                        .orderDate(LocalDate.now().minusDays(1))
                        .status(OrderStatus.CANCELED)
                        .user(user)
                        .build();
                canceled.setItems(List.of(
                        OrderItem.builder().order(canceled).product(keyboard).quantity(5).unitPrice(BigDecimal.valueOf(1200000)).build()
                ));

                purchaseOrderRepository.saveAll(List.of(completed1, completed2, canceled));
            }
        };
    }
}
