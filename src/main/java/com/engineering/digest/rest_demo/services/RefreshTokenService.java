package com.engineering.digest.rest_demo.services;

import com.engineering.digest.rest_demo.exception.ResourceNotFoundException;
import com.engineering.digest.rest_demo.model.RefreshToken;
import com.engineering.digest.rest_demo.model.User;
import com.engineering.digest.rest_demo.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    public RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshExpiration));
        refreshToken.setRevoked(false);
        log.info("Creating refresh token for user {}", user.getName());
        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public RefreshToken rotateRefreshToken(@NotNull RefreshToken oldRefreshToken) {
        oldRefreshToken.setRevoked(true);
        refreshTokenRepository.save(oldRefreshToken);
        log.info("Rotating refresh token for user: {}", oldRefreshToken.getUser().getName());
        return createRefreshToken(oldRefreshToken.getUser());
    }

    public RefreshToken verifyRefreshToken(String token) {
        RefreshToken oldRefreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Refresh token not found"));

        if(oldRefreshToken.isRevoked()){
            log.warn("Refresh token has been revoked for user {}", oldRefreshToken.getUser().getName());
            throw new IllegalArgumentException("Refresh token is not Valid");
        }

        if(oldRefreshToken.getExpiryDate().isBefore(Instant.now())){
            refreshTokenRepository.delete(oldRefreshToken);
            log.warn("Expired refresh token for user {}",oldRefreshToken.getUser().getName());
            throw new IllegalArgumentException("Expired refresh token is not Valid");
        }

        return oldRefreshToken;
    }

    @Transactional
    public void logoutByToken(@NotNull String token){
        refreshTokenRepository.findByToken(token)
                .ifPresent(r -> revokeAllUserTokens(r.getUser()));
    }

    public void revokeAllUserTokens(@NonNull User user){
        log.info("Revoking all user tokens for user {}", user.getName());
        refreshTokenRepository.deleteByUser(user);
    }
}
