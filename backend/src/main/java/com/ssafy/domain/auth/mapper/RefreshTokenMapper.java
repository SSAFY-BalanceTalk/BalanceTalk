package com.ssafy.domain.auth.mapper;

import com.ssafy.domain.auth.model.RefreshToken;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Optional;

@Mapper
public interface RefreshTokenMapper {
    int createRefreshToken(RefreshToken token);
    Optional<Long> getUserIdByValidToken(String tokenHash, LocalDateTime now);
    int deleteByTokenHash(String tokenHash);
    int deleteExpiredByUserId(long userId, LocalDateTime now);
}
