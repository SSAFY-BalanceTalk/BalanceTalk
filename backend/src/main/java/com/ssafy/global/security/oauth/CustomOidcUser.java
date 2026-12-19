package com.ssafy.global.security.oauth;

import com.ssafy.domain.user.model.User;
import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.List;

@Getter
public class CustomOidcUser extends DefaultOidcUser {
    private final Long userId;
    private final String role;
    private final boolean nicknameConfigured;

    public CustomOidcUser(User user, OidcUser oidcUser) {

        super(List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole())),
                oidcUser.getIdToken(),
                oidcUser.getUserInfo(),
                "sub");
        this.userId = user.getId();
        this.nicknameConfigured = user.isNicknameConfigured();
        this.role = user.getRole();
    }
}
