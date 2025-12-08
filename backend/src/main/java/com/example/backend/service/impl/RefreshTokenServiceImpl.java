package com.example.backend.service.impl;

import com.example.backend.entity.RefreshToken;
import com.example.backend.entity.User;
import com.example.backend.repository.RefreshTokenRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.JwtUtils;
import com.example.backend.security.UserDetailsImpl;
import com.example.backend.service.RefreshTokenService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    @Value("${app.jwtRefreshExpirationMs}")
    private Long refreshTokenDurationMs;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;

    @Override
    @Transactional
    public RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        //upsert strategy (update or create)
        //searching if the token already exists for this user
        RefreshToken refreshToken = refreshTokenRepository.findByUser(user)
                ///then we create another token
                .orElse(new RefreshToken());
        //we update the values now
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        refreshToken.setToken(UUID.randomUUID().toString());
        //then we save
        RefreshToken savedToken = refreshTokenRepository.save(refreshToken);
        System.out.println("Refresh Token saved en BDD : " + savedToken.getToken() + " pour l'user " + userId);
        return savedToken;
    }

    @Override
    public RefreshToken verifyExpiration(RefreshToken token) {
        //if the date of expiration is before now we continue
        if (token.getExpiryDate().compareTo(Instant.now()) < 0){
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token was expired. Please make a new signin request");
        }
        return token;
    }

    @Override
    @Transactional
    public int deleteByUserId(Long userId) {
        return refreshTokenRepository.deleteByUser(userRepository.findById(userId).get());
    }

    @Override
    @Transactional
    public String generateNewAccessToken(String refreshToken) {
        return refreshTokenRepository.findByToken(refreshToken)
                //check the date
                .map(this::verifyExpiration)
                //getting the user
                .map(RefreshToken::getUser)
                .map(user -> {
                    //generate a new JWT
                    UserDetailsImpl userDetails = UserDetailsImpl.build(user);

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                    return jwtUtils.generateJwtToken(authentication);
                })
                .orElseThrow(() -> new RuntimeException("Refresh token is not in database!"));
    }
}
