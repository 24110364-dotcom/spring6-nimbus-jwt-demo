package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemoController {

    @GetMapping("/profile")
    public ResponseEntity<Object> profile(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Truy cập tài nguyên bảo vệ thành công!",
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities()
        ));
    }

    @GetMapping("/admin/dashboard")
    public ResponseEntity<Object> adminDashboard(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "message", "Chào mừng ADMIN",
                "user", authentication.getName()
        ));
    }
}