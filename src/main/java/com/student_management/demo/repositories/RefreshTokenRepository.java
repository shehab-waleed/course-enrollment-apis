package com.student_management.demo.repositories;

import com.student_management.demo.entities.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select refreshToken from RefreshToken refreshToken where refreshToken.tokenHash = :tokenHash")
    Optional<RefreshToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    @Modifying
    @Query("update RefreshToken refreshToken set refreshToken.revokedAt = :revokedAt " +
           "where refreshToken.familyId = :familyId and refreshToken.revokedAt is null")
    int revokeFamily(@Param("familyId") String familyId, @Param("revokedAt") LocalDateTime revokedAt);

    @Modifying
    @Query("delete from RefreshToken token " +
           "where token.expiresAt < :expiredBefore " +
           "or (token.revokedAt is not null and token.revokedAt < :revokedBefore)")
    int deleteExpiredOrRevoked(@Param("expiredBefore") LocalDateTime expiredBefore,
                               @Param("revokedBefore") LocalDateTime revokedBefore);
}
