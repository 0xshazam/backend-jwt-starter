package com.example.backend.service;

import com.example.backend.entity.RefreshToken;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(Long userId);
    RefreshToken verifyExpiration(RefreshToken token);
    int deleteByUserId(Long userId);
    String generateNewAccessToken(String refreshToken);
}
