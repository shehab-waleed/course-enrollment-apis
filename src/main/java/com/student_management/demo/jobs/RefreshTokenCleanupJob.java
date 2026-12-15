package com.student_management.demo.jobs;

import com.student_management.demo.services.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class RefreshTokenCleanupJob {
    private final RefreshTokenService refreshTokenService;

    @Scheduled(cron = "${app.refresh-token.cleanup-cron}")
    public void cleanup() {
        int deleted = refreshTokenService.cleanupExpiredAndRevoked(LocalDateTime.now());

        log.info("Deleted {} expired or revoked refresh tokens", deleted);
    }
}
