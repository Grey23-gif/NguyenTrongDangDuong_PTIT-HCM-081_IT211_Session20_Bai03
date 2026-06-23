package com.example.bt3.service;

import java.math.BigDecimal;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.bt3.dto.OrderSummaryDto;
import com.example.bt3.entity.AppUser;
import com.example.bt3.entity.OrderStatus;
import com.example.bt3.entity.PurchaseOrder;
import com.example.bt3.repository.AppUserRepository;
import com.example.bt3.repository.PurchaseOrderRepository;

@Service
@RequiredArgsConstructor
public class OrderSummaryService {
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final AppUserRepository appUserRepository;

    public OrderSummaryDto mySummary() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser user = appUserRepository.findByUsername(username).orElseThrow();
        List<PurchaseOrder> orders = purchaseOrderRepository.findAllByUserId(user.getId());

        List<PurchaseOrder> completedOrders = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .toList();

        double totalSpent = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())).doubleValue())
                .sum();

        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .toList();

        return new OrderSummaryDto(totalSpent, purchasedItems);
    }
}
