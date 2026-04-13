package com.example.shipment.shipment.controller;

import com.example.shipment.shipment.dto.AuthDto;
import com.example.shipment.shipment.dto.UserDto;
import com.example.shipment.shipment.service.AuthService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@AllArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthDto.LoginResponse> login(@RequestBody AuthDto.LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto.UserResponse> register(@RequestBody UserDto.CreateUserRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }
}
