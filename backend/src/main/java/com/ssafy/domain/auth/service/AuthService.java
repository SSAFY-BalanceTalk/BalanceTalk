package com.ssafy.domain.auth.service;

import com.ssafy.domain.auth.dto.TokenResponse;

public interface AuthService {
    /** 로그인할 때마다 새 Refresh Token을 만들어 저장하고 원문을 돌려준다. */
    String issueRefreshToken(long userId);

    /** Refresh Token이 유효하면 새 Access Token을 발급한다. */
    TokenResponse refresh(String refreshToken);

    /** 이 브라우저의 Refresh Token만 폐기한다. */
    void logout(String refreshToken);
}
