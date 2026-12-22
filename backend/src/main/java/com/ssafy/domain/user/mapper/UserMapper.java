package com.ssafy.domain.user.mapper;

import com.ssafy.domain.user.dto.UserStatsResponse;
import com.ssafy.domain.user.model.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.Optional;

@Mapper
public interface UserMapper {
    Optional<User> getUserById(long id);
    UserStatsResponse getUserStats(long id);
    Optional<User> getUserByProvider(String provider, String providerId);
    int restoreUser(long id);
    int createUser(User user);
    int updateUser(User user);
    int deleteUser(long id);
}