package com.example.demo.controller;

import com.example.demo.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody Map<String, String> body){
        return ResponseEntity.ok(authService.login(body.get("username"), body.get("password")));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Object> refresh(@RequestBody Map<String, String> body){
        return ResponseEntity.ok(authService.refresh(body.get("refreshToken")));
    }

    @PostMapping("/revoke")
    public ResponseEntity<Object> revoke(@RequestBody Map<String, String> body){
        if (body.containsKey("token")) {
            authService.revokeToken(body.get("token"));
        } else if (body.containsKey("username")) {
            authService.revokeAllUserTokens(body.get("username"));
        }
        return ResponseEntity.ok(Map.of("message", "Token đã được thu hồi (revoked)"));
    }
}