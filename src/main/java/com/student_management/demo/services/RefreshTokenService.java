package com.student_management.demo.services;

import com.student_management.demo.config.JwtProperties;
import com.student_management.demo.config.RefreshTokenCleanupProperties;
import com.student_management.demo.entities.RefreshToken;
import com.student_management.demo.entities.User;
import com.student_management.demo.repositories.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;
    private final RefreshTokenCleanupProperties cleanupProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public String issue(User user) {
        return create(user, UUID.randomUUID().toString(), null);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public RotationResult rotate(String rawToken) {
        RefreshToken currentToken = refreshTokenRepository.findByTokenHashForUpdate(hash(rawToken))
                .orElseThrow(this::invalidRefreshToken);

        LocalDateTime now = LocalDateTime.now();

        if (currentToken.getRevokedAt() != null) {
            refreshTokenRepository.revokeFamily(currentToken.getFamilyId(), now);

            throw invalidRefreshToken();
        }

        if (!currentToken.getExpiresAt().isAfter(now)) {
            throw invalidRefreshToken();
        }

        String newRawToken = create(currentToken.getUser(), currentToken.getFamilyId(), currentToken);

        return new RotationResult(currentToken.getUser().getUsername(), newRawToken);
    }

    @Transactional
    public void revoke(String rawToken) {
        refreshTokenRepository.findByTokenHashForUpdate(hash(rawToken))
                .filter(token -> token.getRevokedAt() == null)
                .ifPresent(token -> token.setRevokedAt(LocalDateTime.now()));
    }

    @Transactional
    public int cleanupExpiredAndRevoked(LocalDateTime now) {
        return refreshTokenRepository.deleteExpiredOrRevoked(
                now,
                now.minus(cleanupProperties.revokedRetention())
        );
    }

    private String create(User user, String familyId, RefreshToken replacedToken) {
        String rawToken = generateRawToken();
        LocalDateTime now = LocalDateTime.now();

        RefreshToken refreshToken = RefreshToken.builder()
                .tokenHash(hash(rawToken))
                .user(user)
                .familyId(familyId)
                .createdAt(now)
                .expiresAt(now.plus(jwtProperties.refreshTokenTtl()))
                .build();

        refreshTokenRepository.save(refreshToken);

        if (replacedToken != null) {
            replacedToken.setRevokedAt(now);
            replacedToken.setReplacedById(refreshToken.getId());
        }

        return rawToken;
    }

    private String generateRawToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private ResponseStatusException invalidRefreshToken() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
    }

    public record RotationResult(String username, String refreshToken) {
    }
}
