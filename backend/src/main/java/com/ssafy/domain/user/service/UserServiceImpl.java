package com.ssafy.domain.user.service;

import com.ssafy.domain.user.dto.UserResponse;
import com.ssafy.domain.user.dto.UserStatsResponse;
import com.ssafy.domain.user.mapper.UserMapper;
import com.ssafy.domain.user.model.User;
import com.ssafy.global.exception.BusinessException;
import com.ssafy.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final String GOOGLE = "GOOGLE";
    private final UserMapper userMapper;

    @Override
    @Transactional
    public User loginGoogleUser(String providerId, String email, String profileImageUrl) {
        User user = userMapper.getUserByProvider(GOOGLE, providerId).orElse(null);

        // 1) 처음 로그인 → 가입
        if (user == null) {
            User newUser = User.ofGoogle(providerId, email, profileImageUrl);
            userMapper.createUser(newUser);   // useGeneratedKeys로 userId 채워짐
            return newUser;
        }

        // 2) 탈퇴했던 회원 → 재활성화 (닉네임 초기화)
        if (user.isDeleted()) {
            userMapper.restoreUser(user.getId());
            user.restore();
        }

        // 3) 로그인 정보 갱신 (구글에서 바뀌었을 수 있음)
        user.setEmail(email);
        user.setProfileImageUrl(profileImageUrl);
        userMapper.updateUser(user);
        return user;
    }

    @Override
    public UserResponse setNickname(long id, String nickname) {
        User user = userMapper.getUserById(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        user.updateNickname(nickname);
        userMapper.updateUser(user);
        return new UserResponse(user.getId(), user.getEmail(), user.getNickname(), true, user.getRole());
    }

    @Override
    public UserResponse getMe(long id) {
        User user = userMapper.getUserById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return new UserResponse(user.getId(), user.getEmail(), user.getNickname(), user.isNicknameConfigured(), user.getRole());
    }

    @Override
    public UserStatsResponse getMyStats(long id) {
        return userMapper.getUserStats(id);
    }
}
