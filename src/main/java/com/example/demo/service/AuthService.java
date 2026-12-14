package com.example.demo.service;

import com.example.demo.entity.TokenEntity;
import com.example.demo.entity.UserEntity;
import com.example.demo.repository.TokenRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.NimbusJwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final NimbusJwtService nimbusJwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            TokenRepository tokenRepository,
            NimbusJwtService nimbusJwtService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.nimbusJwtService = nimbusJwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public Map<String, String> login(String username, String rawPassword) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new RuntimeException("Sai mật khẩu");
        }

        revokeAllUserTokens(user.getUsername());

        String accessToken = nimbusJwtService.generateAccessToken(user.getUsername(), user.getRole());
        String refreshToken = nimbusJwtService.generateRefreshToken(user.getUsername(), user.getRole());

        tokenRepository.save(new TokenEntity(
                accessToken, "ACCESS", user.getUsername(), false,
                nimbusJwtService.extractExpiration(accessToken)
        ));
        tokenRepository.save(new TokenEntity(
                refreshToken, "REFRESH", user.getUsername(), false,
                nimbusJwtService.extractExpiration(refreshToken)
        ));

        return Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "tokenType", "Bearer"
        );
    }

    public Map<String, String> refresh(String refreshToken) {
        if (!nimbusJwtService.isSignatureAndExpirationValid(refreshToken)) {
            throw new RuntimeException("Refresh token không hợp lệ hoặc đã hết hạn");
        }

        String type = nimbusJwtService.extractClaim(refreshToken, "type");
        if (!"REFRESH".equals(type)) {
            throw new RuntimeException("Token gửi lên không phải Refresh token");
        }

        TokenEntity storedToken = tokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token không tồn tại trong hệ thống"));

        if (storedToken.isRevoked() || storedToken.getExpiresAt().isBefore(Instant.now())) {
            throw new RuntimeException("Refresh token đã bị thu hồi hoặc hết hạn");
        }

        String username = nimbusJwtService.extractUsername(refreshToken);
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        List<TokenEntity> activeTokens = tokenRepository.findAllByUsernameAndRevokedFalse(username);
        for (TokenEntity t : activeTokens) {
            if ("ACCESS".equals(t.getTokenType())) {
                t.setRevoked(true);
                tokenRepository.save(t);
            }
        }

        String newAccessToken = nimbusJwtService.generateAccessToken(user.getUsername(), user.getRole());
        tokenRepository.save(new TokenEntity(
                newAccessToken, "ACCESS", user.getUsername(), false,
                nimbusJwtService.extractExpiration(newAccessToken)
        ));

        return Map.of(
                "accessToken", newAccessToken,
                "refreshToken", refreshToken,
                "tokenType", "Bearer"
        );
    }

    public void revokeToken(String token) {
        TokenEntity storedToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token không tồn tại"));
        storedToken.setRevoked(true);
        tokenRepository.save(storedToken);
    }

    public void revokeAllUserTokens(String username) {
        List<TokenEntity> tokens = tokenRepository.findAllByUsernameAndRevokedFalse(username);
        for (TokenEntity t : tokens) {
            t.setRevoked(true);
        }
        tokenRepository.saveAll(tokens);
    }
}