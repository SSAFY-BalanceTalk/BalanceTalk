package com.ssafy.global.security.oauth;

import com.ssafy.domain.auth.service.AuthService;
import com.ssafy.global.security.jwt.JwtTokenProvider;
import com.ssafy.global.security.jwt.RefreshTokenCookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthService authService;
    private final RefreshTokenCookie refreshTokenCookie;
    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest req,
                                        HttpServletResponse res,
                                        Authentication authentication) throws IOException {
        CustomOidcUser user = (CustomOidcUser) authentication.getPrincipal();
        String accessToken = jwtTokenProvider.createAccessToken(user.getUserId(), user.getRole());
        String refreshToken = authService.issueRefreshToken(user.getUserId());
        res.addHeader(HttpHeaders.SET_COOKIE, refreshTokenCookie.create(refreshToken).toString());

        String redirectUrl = frontendUrl + "/oauth/callback" +
                "#accessToken=" + accessToken + "&nicknameConfigured=" + user.isNicknameConfigured();

        clearAuthenticationAttributes(req);
        getRedirectStrategy().sendRedirect(req, res, redirectUrl);

    }
}
