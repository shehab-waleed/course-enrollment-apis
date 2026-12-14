package com.student_management.demo.services;

import com.student_management.demo.DTOs.LoginRequest;
import com.student_management.demo.DTOs.LoginResponse;
import com.student_management.demo.DTOs.RegisterUserRequest;
import com.student_management.demo.DTOs.UserDetails;
import com.student_management.demo.entities.User;
import com.student_management.demo.entities.UserPrincipal;
import com.student_management.demo.enums.Role;
import com.student_management.demo.exceptions.AuthenticationException;
import com.student_management.demo.exceptions.EmailOrUsernameIsNotUnique;
import com.student_management.demo.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public UserDetails register(RegisterUserRequest registerUserRequest) {
        String email = registerUserRequest.email().toLowerCase(Locale.ROOT);
        String username = registerUserRequest.username().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(email)
            || userRepository.existsByUsernameIgnoreCase(username)
        )
        {
            throw new EmailOrUsernameIsNotUnique();
        }

        User user = User.builder()
                .fullName(registerUserRequest.fullName())
                .email(email)
                .username(username)
                .createdAt(LocalDateTime.now())
                .password(bCryptPasswordEncoder.encode(registerUserRequest.password()))
                .role(Role.STUDENT)
                .build();

        userRepository.saveAndFlush(user);

        return UserDetails.of(user);
    }

    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password())
            );
        } catch (org.springframework.security.core.AuthenticationException exception) {
            throw new AuthenticationException("Invalid username or password");
        }

        User user = ((UserPrincipal) authentication.getPrincipal()).getUser();

        return LoginResponse.builder()
                .token(
                        jwtService.generateToken(user.getUsername())
                )
                .refreshToken(
                        refreshTokenService.issue(user)
                )
                .build();
    }

    public LoginResponse refresh(String refreshToken) {
        RefreshTokenService.RotationResult rotation = refreshTokenService.rotate(refreshToken);

        return LoginResponse.builder()
                .token(
                        jwtService.generateToken(rotation.username())
                )
                .refreshToken(
                        rotation.refreshToken()
                )
                .build();
    }

    public void logout(String refreshToken) {
        refreshTokenService.revoke(refreshToken);
    }
}
