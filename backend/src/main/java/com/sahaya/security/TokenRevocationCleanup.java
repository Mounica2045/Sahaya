package com.sahaya.security;

import com.sahaya.repository.RevokedTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class TokenRevocationCleanup {
    private final RevokedTokenRepository revokedTokens;

    public TokenRevocationCleanup(RevokedTokenRepository revokedTokens) {
        this.revokedTokens = revokedTokens;
    }

    @Scheduled(fixedDelayString = "${app.security.jwt.revocation-cleanup-interval:PT1H}")
    @Transactional
    public void deleteExpiredTokens() {
        revokedTokens.deleteExpired(Instant.now());
    }
}
