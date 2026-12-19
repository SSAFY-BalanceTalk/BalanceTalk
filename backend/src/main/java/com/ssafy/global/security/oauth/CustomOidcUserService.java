package com.ssafy.global.security.oauth;

import com.ssafy.domain.user.model.User;
import com.ssafy.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {
    private final UserService userService;
    @Override
    public OidcUser loadUser(OidcUserRequest req) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(req);
        User user = userService.loginGoogleUser(
                oidcUser.getSubject(),   // sub: 구글 고유 ID
                oidcUser.getEmail(),
                oidcUser.getPicture()
        );
        return new CustomOidcUser(user, oidcUser);
    }
}
