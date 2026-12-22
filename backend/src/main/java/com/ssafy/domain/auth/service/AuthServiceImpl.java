package com.ssafy.domain.auth.service;

import com.ssafy.domain.auth.dto.TokenResponse;
import com.ssafy.domain.auth.mapper.RefreshTokenMapper;
import com.ssafy.domain.auth.model.RefreshToken;
import com.ssafy.domain.user.mapper.UserMapper;
import com.ssafy.domain.user.model.User;
import com.ssafy.global.exception.BusinessException;
import com.ssafy.global.exception.ErrorCode;
import com.ssafy.global.security.jwt.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthServiceImpl implements AuthService {
    private final SecureRandom random = new SecureRandom();
    private final RefreshTokenMapper refreshTokenMapper;
    private final UserMapper userMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final Duration refreshTokenExpiration;

    public AuthServiceImpl(RefreshTokenMapper refreshTokenMapper, UserMapper userMapper,
                           JwtTokenProvider jwtTokenProvider,
                           @Value("${jwt.refresh-token-expiration}") Duration refreshTokenExpiration) {
        this.refreshTokenMapper = refreshTokenMapper;
        this.userMapper = userMapper;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    @Override
    @Transactional
    public String issueRefreshToken(long userId) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        LocalDateTime now = LocalDateTime.now();
        refreshTokenMapper.deleteExpiredByUserId(userId, now);
        refreshTokenMapper.createRefreshToken(new RefreshToken(userId, hash(token), now.plus(refreshTokenExpiration)));
        return token;
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse refresh(String refreshToken) {
        if (refreshToken == null) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        // getUserById는 탈퇴한 회원을 제외한다.
        User user = refreshTokenMapper.getUserIdByValidToken(hash(refreshToken), LocalDateTime.now())
                .flatMap(userMapper::getUserById)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));
        return new TokenResponse(jwtTokenProvider.createAccessToken(user.getId(), user.getRole()));
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken != null) {
            refreshTokenMapper.deleteByTokenHash(hash(refreshToken));
        }
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
