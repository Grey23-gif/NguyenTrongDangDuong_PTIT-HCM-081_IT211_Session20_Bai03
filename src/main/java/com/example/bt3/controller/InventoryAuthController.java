package com.example.bt3.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt3.dto.AuthResponse;
import com.example.bt3.dto.LoginRequest;
import com.example.bt3.dto.MessageResponse;
import com.example.bt3.dto.RefreshTokenRequest;
import com.example.bt3.service.InventoryAuthService;

@RestController
@RequestMapping("/api/inventory/auth")
@RequiredArgsConstructor
public class InventoryAuthController {
    private final InventoryAuthService inventoryAuthService;

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return inventoryAuthService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody RefreshTokenRequest request) {
        return inventoryAuthService.refresh(request);
    }

    @PostMapping("/logout")
    public MessageResponse logout() {
        return inventoryAuthService.logout();
    }
}
