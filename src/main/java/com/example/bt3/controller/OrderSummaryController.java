package com.example.bt3.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt3.dto.OrderSummaryDto;
import com.example.bt3.service.OrderSummaryService;

@RestController
@RequestMapping("/api/inventory/orders")
@RequiredArgsConstructor
public class OrderSummaryController {
    private final OrderSummaryService orderSummaryService;

    @GetMapping("/my-summary")
    public OrderSummaryDto mySummary() {
        return orderSummaryService.mySummary();
    }
}
