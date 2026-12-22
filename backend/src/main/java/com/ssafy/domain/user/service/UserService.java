package com.ssafy.domain.user.service;

import com.ssafy.domain.user.dto.UserResponse;
import com.ssafy.domain.user.dto.UserStatsResponse;
import com.ssafy.domain.user.model.User;

public interface UserService {
    User loginGoogleUser(String providerId, String email, String profileImageUrl);

    UserResponse setNickname(long id, String nickname);
    UserResponse getMe(long userId);
    UserStatsResponse getMyStats(long userId);
}