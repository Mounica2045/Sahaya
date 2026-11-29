package com.sahaya.repository;

import com.sahaya.entity.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, UUID> {
    boolean existsByTokenIdAndExpiresAtAfter(UUID tokenId, Instant now);

    @Modifying
    @Query("delete from RevokedToken token where token.expiresAt <= :now")
    int deleteExpired(@Param("now") Instant now);
}
