package com.student_management.demo.config;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.refresh-token")
public record RefreshTokenCleanupProperties(
        @NotBlank
        String cleanupCron,

        @NotNull
        Duration revokedRetention
) {
    @AssertTrue(message = "revoked retention must be positive")
    public boolean isRevokedRetentionPositive() {
        return revokedRetention != null && !revokedRetention.isNegative() && !revokedRetention.isZero();
    }
}
