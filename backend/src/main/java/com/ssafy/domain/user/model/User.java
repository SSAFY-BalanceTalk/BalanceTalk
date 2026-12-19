package com.ssafy.domain.user.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class User {
    private Long id;
    private String provider;
    private String providerId;
    private String email;
    private String nickname;
    private String profileImageUrl;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private UserStatus status;

    public static User ofGoogle(String providerId, String email, String profileImageUrl) {
        User user = new User();
        user.provider = "GOOGLE";
        user.providerId = providerId;
        user.email = email;
        user.profileImageUrl = profileImageUrl;
        user.role = "USER";
        user.status = UserStatus.ACTIVE;
        return user;
    }

    public void restore() {
        this.status = UserStatus.ACTIVE;
        this.nickname = null;
        this.deletedAt = null;
    }
    public String updateNickname(String nickname) {
        this.nickname = nickname;
        return nickname;
    }

    public boolean isNicknameConfigured() {
        return nickname != null;
    }


    public boolean isDeleted() {
        return status == UserStatus.DELETED;
    }
}