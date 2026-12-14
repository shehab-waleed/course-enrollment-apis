package com.student_management.demo.controllers;

import com.student_management.demo.DTOs.LoginRequest;
import com.student_management.demo.DTOs.LoginResponse;
import com.student_management.demo.DTOs.RefreshTokenRequest;
import com.student_management.demo.DTOs.RegisterUserRequest;
import com.student_management.demo.DTOs.UserDetails;
import com.student_management.demo.exceptions.AuthenticationException;
import com.student_management.demo.exceptions.EmailOrUsernameIsNotUnique;
import com.student_management.demo.services.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@SecurityRequirements
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserDetails> register(@RequestBody RegisterUserRequest registerUserRequest)
    {
        try {
            UserDetails userDetails = authService.register(registerUserRequest);

            return ResponseEntity.created(URI.create("/api/users/" + userDetails.id()))
                    .body(userDetails);
        }catch (EmailOrUsernameIsNotUnique e){
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        try {
            return ResponseEntity.ok(authService.login(loginRequest));
        } catch (AuthenticationException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@RequestBody RefreshTokenRequest refreshTokenRequest) {
        return ResponseEntity.ok()
                .body(authService.refresh(refreshTokenRequest.refreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody RefreshTokenRequest refreshTokenRequest) {
        authService.logout(refreshTokenRequest.refreshToken());

        return ResponseEntity.noContent().build();
    }
}
