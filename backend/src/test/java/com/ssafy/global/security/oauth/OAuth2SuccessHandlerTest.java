package com.ssafy.global.security.oauth;

import com.ssafy.domain.auth.service.AuthService;
import com.ssafy.global.security.jwt.JwtTokenProvider;
import com.ssafy.global.security.jwt.RefreshTokenCookie;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OAuth2SuccessHandlerTest {

    @Test
    void 로그인하면_RefreshToken은_쿠키로만_보낸다() throws Exception {
        var tokens = mock(JwtTokenProvider.class);
        var auth = mock(AuthService.class);
        var user = mock(CustomOidcUser.class);
        when(user.getUserId()).thenReturn(1L);
        when(user.getRole()).thenReturn("USER");
        when(tokens.createAccessToken(1L, "USER")).thenReturn("access");
        when(auth.issueRefreshToken(1L)).thenReturn("refresh-raw");
        var handler = new OAuth2SuccessHandler(tokens, auth, new RefreshTokenCookie(Duration.ofDays(14), false));
        ReflectionTestUtils.setField(handler, "frontendUrl", "http://localhost:5173");
        var response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(new MockHttpServletRequest(), response, new TestingAuthenticationToken(user, null));

        assertEquals("http://localhost:5173/oauth/callback#accessToken=access&nicknameConfigured=false",
                response.getRedirectedUrl());
        String cookie = response.getHeader("Set-Cookie");
        assertTrue(cookie.startsWith("refreshToken=refresh-raw; Path=/api/auth; Max-Age=1209600;"), cookie);
        assertTrue(cookie.contains("HttpOnly") && cookie.contains("SameSite=Lax"), cookie);
    }
}
