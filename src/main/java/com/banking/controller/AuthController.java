package com.banking.controller;

import com.banking.config.AppProperties;
import com.banking.dto.LoginRequest;
import com.banking.dto.LoginResponse;
import com.banking.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwtService;
    private final AppProperties appProperties;

    public AuthController(JwtService jwtService, AppProperties appProperties) {
        this.jwtService = jwtService;
        this.appProperties = appProperties;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        String expectedPassword = appProperties.getDemoUsers().get(request.username());
        if (expectedPassword == null || !expectedPassword.equals(request.password())) {
            return ResponseEntity.status(401).build();
        }
        String token = jwtService.createToken(request.username());
        return ResponseEntity.ok(new LoginResponse(token, "Bearer"));
    }
}
