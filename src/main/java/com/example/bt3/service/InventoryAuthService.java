package com.example.bt3.service;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.bt3.dto.AuthResponse;
import com.example.bt3.dto.LoginRequest;
import com.example.bt3.dto.MessageResponse;
import com.example.bt3.dto.RefreshTokenRequest;
import com.example.bt3.entity.AppUser;
import com.example.bt3.entity.UserToken;
import com.example.bt3.repository.AppUserRepository;
import com.example.bt3.repository.UserTokenRepository;
import com.example.bt3.security.JwtService;

@Service
@RequiredArgsConstructor
public class InventoryAuthService {
    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (BadCredentialsException ex) {
            throw new IllegalArgumentException("Sai tên đăng nhập hoặc mật khẩu");
        }
        AppUser user = appUserRepository.findByUsername(request.username()).orElseThrow();
        revokeAll(user);
        UserToken session = userTokenRepository.save(UserToken.builder()
                .refreshToken("pending")
                .revoked(false)
                .expired(false)
                .user(user)
                .createdAt(LocalDateTime.now())
                .build());
        String accessToken = jwtService.generateAccessToken(user, session.getId());
        String refreshToken = jwtService.generateRefreshToken(user, session.getId());
        session.setRefreshToken(refreshToken);
        userTokenRepository.save(session);
        return new AuthResponse(accessToken, refreshToken, "Đăng nhập thành công");
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        String username = jwtService.extractUsername(request.refreshToken());
        Long sessionId = jwtService.extractSessionId(request.refreshToken());
        AppUser user = appUserRepository.findByUsername(username).orElseThrow();
        UserToken userToken = userTokenRepository.findById(sessionId)
                .filter(token -> !token.isRevoked() && !token.isExpired())
                .filter(token -> token.getRefreshToken().equals(request.refreshToken()))
                .orElseThrow(() -> new IllegalArgumentException("Refresh Token không hợp lệ"));
        if (!jwtService.isTokenValid(request.refreshToken(), user)) {
            userToken.setExpired(true);
            userTokenRepository.save(userToken);
            throw new IllegalArgumentException("Refresh Token đã hết hạn");
        }
        String accessToken = jwtService.generateAccessToken(user, userToken.getId());
        return new AuthResponse(accessToken, request.refreshToken(), "Cấp mới Access Token thành công");
    }

    public MessageResponse logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            AppUser user = appUserRepository.findByUsername(authentication.getName()).orElseThrow();
            revokeAll(user);
        }
        SecurityContextHolder.clearContext();
        return new MessageResponse("Đăng xuất thành công");
    }

    private void revokeAll(AppUser user) {
        List<UserToken> tokens = userTokenRepository.findAllByUserIdAndRevokedFalseAndExpiredFalse(user.getId());
        tokens.stream().forEach(token -> {
            token.setRevoked(true);
            token.setExpired(true);
        });
        userTokenRepository.saveAll(tokens);
    }
}
