package com.ssafy.domain.user.controller;

import com.ssafy.domain.user.dto.UserNicknameRequest;
import com.ssafy.domain.user.dto.UserResponse;
import com.ssafy.domain.user.dto.UserStatsResponse;
import com.ssafy.domain.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal long id){
        return userService.getMe(id);
    }

    @GetMapping("/me/stats")
    public UserStatsResponse myStats(@AuthenticationPrincipal long id){
        return userService.getMyStats(id);
    }

    @PatchMapping("/me/nickname")
    public UserResponse setNickname(@AuthenticationPrincipal long id,  @Valid @RequestBody UserNicknameRequest request){
        return userService.setNickname(id, request.nickname());
    }
}