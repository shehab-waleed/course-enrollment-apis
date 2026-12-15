package com.student_management.demo.auth;

import com.student_management.demo.entities.RefreshToken;
import com.student_management.demo.entities.User;
import com.student_management.demo.enums.Role;
import com.student_management.demo.support.ApiIntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RefreshTokenCleanupIntegrationTest extends ApiIntegrationTestSupport {

    @Test
    void cleanupDeletesExpiredAndOldRevokedTokens() {
        User user = createUser("cleanupuser", Role.STUDENT);
        LocalDateTime now = LocalDateTime.now();
        RefreshToken expired = saveToken(user, now.minusHours(1), null);
        RefreshToken oldRevoked = saveToken(user, now.plusDays(1), now.minusDays(8));
        RefreshToken recentRevoked = saveToken(user, now.plusDays(1), now.minusDays(1));
        RefreshToken active = saveToken(user, now.plusDays(1), null);

        int deleted = refreshTokenService.cleanupExpiredAndRevoked(now);

        assertThat(deleted).isEqualTo(2);
        assertThat(refreshTokenRepository.findById(expired.getId())).isEmpty();
        assertThat(refreshTokenRepository.findById(oldRevoked.getId())).isEmpty();
        assertThat(refreshTokenRepository.findById(recentRevoked.getId())).isPresent();
        assertThat(refreshTokenRepository.findById(active.getId())).isPresent();
    }

    private RefreshToken saveToken(User user, LocalDateTime expiresAt, LocalDateTime revokedAt) {
        return refreshTokenRepository.saveAndFlush(RefreshToken.builder()
                .tokenHash(UUID.randomUUID().toString())
                .user(user)
                .familyId(UUID.randomUUID().toString())
                .createdAt(LocalDateTime.now().minusDays(10))
                .expiresAt(expiresAt)
                .revokedAt(revokedAt)
                .build());
    }
}
