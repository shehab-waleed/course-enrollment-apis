package com.student_management.demo.controllers;

import com.student_management.demo.DTOs.LoginRequest;
import com.student_management.demo.aspects.LogRequestDuration;
import com.student_management.demo.DTOs.LoginResponse;
import com.student_management.demo.DTOs.RefreshTokenRequest;
import com.student_management.demo.DTOs.RegisterUserRequest;
import com.student_management.demo.DTOs.UserDetails;
import com.student_management.demo.services.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@LogRequestDuration
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@SecurityRequirements
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserDetails> register(@Valid @RequestBody RegisterUserRequest registerUserRequest)
    {
        UserDetails userDetails = authService.register(registerUserRequest);

        return ResponseEntity.created(URI.create("/api/users/" + userDetails.id()))
                .body(userDetails);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {
        return ResponseEntity.ok()
                .body(authService.refresh(refreshTokenRequest.refreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {
        authService.logout(refreshTokenRequest.refreshToken());

        return ResponseEntity.noContent().build();
    }
}
