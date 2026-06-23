package com.example.bt3.dto;

import java.util.List;

public record OrderSummaryDto(double totalSpent, List<String> purchasedItems) {}
