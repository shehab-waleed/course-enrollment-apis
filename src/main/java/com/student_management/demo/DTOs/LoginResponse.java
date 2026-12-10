package com.student_management.demo.DTOs;

import lombok.Builder;

@Builder
public record LoginResponse(
        String token,
        String refreshToken
) {
}
