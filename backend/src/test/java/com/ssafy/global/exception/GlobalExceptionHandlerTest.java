package com.ssafy.global.exception;

import com.ssafy.domain.topic.controller.TopicController;
import com.ssafy.domain.topic.service.TopicService;
import com.ssafy.domain.user.controller.UserController;
import com.ssafy.domain.user.dto.UserResponse;
import com.ssafy.domain.user.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {
    private final TopicService topics = mock(TopicService.class);
    private final UserService users = mock(UserService.class);
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new TopicController(topics), new UserController(users))
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .setControllerAdvice(new GlobalExceptionHandler()).build();

    @BeforeEach
    void login() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(1L, null, List.of()));
    }

    @AfterEach
    void logout() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void 없는_주제와_회원은_404다() throws Exception {
        when(topics.getTopic(9)).thenThrow(new BusinessException(ErrorCode.TOPIC_NOT_FOUND));
        when(users.getMe(1)).thenThrow(new BusinessException(ErrorCode.USER_NOT_FOUND));

        expect(mvc.perform(get("/api/topics/9")), 404, "TOPIC_NOT_FOUND", "주제를 찾을 수 없습니다.");
        expect(mvc.perform(get("/api/users/me")), 404, "USER_NOT_FOUND", "사용자를 찾을 수 없습니다.");
    }

    @Test
    void ResponseStatusException은_상태와_문구를_유지한다() throws Exception {
        when(topics.getTopic(1)).thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "이미 참여 중입니다."));
        when(topics.getTopic(2)).thenThrow(new ResponseStatusException(HttpStatus.CONFLICT));

        expect(mvc.perform(get("/api/topics/1")), 409, "CONFLICT", "이미 참여 중입니다.");
        expect(mvc.perform(get("/api/topics/2")), 409, "CONFLICT", "지금은 처리할 수 없는 요청입니다.");
    }

    @Test
    void 잘못된_요청은_400이고_내부_오류는_내용을_숨긴다() throws Exception {
        when(topics.getTopic(3)).thenThrow(new IllegalStateException("비밀"));

        expect(mvc.perform(get("/api/topics/abc")), 400, "BAD_REQUEST", "요청 내용을 확인해 주세요.");
        expect(nickname("{"), 400, "BAD_REQUEST", "요청 내용을 확인해 주세요.");
        expect(mvc.perform(get("/api/topics/3")), 500, "INTERNAL_SERVER_ERROR",
                "서버에서 문제가 생겼습니다. 잠시 후 다시 시도해 주세요.");
    }

    @Test
    void 닉네임은_앞뒤_공백을_빼고_2자에서_12자다() throws Exception {
        expect(nickname("{\"nickname\":\" 가 \"}"), 400, "BAD_REQUEST", "닉네임은 2~12자로 입력해 주세요.");
        expect(nickname("{\"nickname\":\"1234567890123\"}"), 400, "BAD_REQUEST", "닉네임은 2~12자로 입력해 주세요.");
        verifyNoInteractions(users);

        when(users.setNickname(1, "새 이름")).thenReturn(new UserResponse(1L, "a@b.c", "새 이름", true, "USER"));
        nickname("{\"nickname\":\"  새 이름  \"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.nickname").value("새 이름"));
    }

    private ResultActions nickname(String body) throws Exception {
        return mvc.perform(patch("/api/users/me/nickname").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private void expect(ResultActions result, int status, String code, String message) throws Exception {
        result.andExpect(status().is(status))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.message").value(message));
    }
}
