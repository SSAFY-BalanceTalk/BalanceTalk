package com.ssafy.domain.judgment.controller;

import com.ssafy.domain.judgment.client.dto.DebateSummary;
import com.ssafy.domain.judgment.client.dto.JudgmentResult;
import com.ssafy.domain.judgment.service.DebateJudge;
import com.ssafy.domain.judgment.service.DebateSummarizer;
import com.ssafy.domain.judgment.service.Verdict;
import com.ssafy.domain.topic.dto.TopicResponse;
import com.ssafy.domain.topic.service.TopicService;
import com.ssafy.global.exception.BusinessException;
import com.ssafy.global.exception.ErrorCode;
import com.ssafy.global.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 가짜 AI로 요청과 응답 형식만 확인하는 테스트 */
class PracticeJudgmentControllerTest {

    private static final String BODY = """
            {"topicId": 1, "openingA": "A 입론", "messages": [{"messageId": 1, "side": "%s", "content": "안녕"}]}
            """;

    private final TopicService topicService = mock(TopicService.class);
    private final DebateSummarizer summarizer = mock(DebateSummarizer.class);
    private final DebateJudge judge = mock(DebateJudge.class);
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new PracticeJudgmentController(topicService, summarizer, judge))
            .setControllerAdvice(new GlobalExceptionHandler()).build();

    @BeforeEach
    void setUp() {
        when(topicService.getTopic(1L)).thenReturn(new TopicResponse(1L, 1L, "어느 계절?", null, "여름", "겨울", null, null));
    }

    @Test
    void 판정_결과를_돌려준다() throws Exception {
        when(judge.judge(argThat(d -> d.sideALabel().equals("여름")
                && d.playerA().openingArgument().equals("A 입론")
                && d.playerB().openingArgument() == null)))
                .thenReturn(new Verdict("B", 70, 71,
                        new JudgmentResult(JudgmentResult.Status.SUCCESS, null, null, null, null, "종합 평가")));

        send("", BODY.formatted("A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.winnerSide").value("B"))
                .andExpect(jsonPath("$.scoreB").value(71))
                .andExpect(jsonPath("$.reason").value("종합 평가"));
    }

    @Test
    void 요약을_돌려준다() throws Exception {
        when(summarizer.summarize(any())).thenReturn(new DebateSummary("A 요약", "B 요약"));

        send("/summary", BODY.formatted("A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summaryA").value("A 요약"));
    }

    @Test
    void AI가_실패하면_502다() throws Exception {
        when(judge.judge(any())).thenThrow(new IllegalStateException("AI 오류"));

        send("", BODY.formatted("A")).andExpect(status().isBadGateway());
    }

    @Test
    void 없는_주제면_404다() throws Exception {
        when(topicService.getTopic(1L)).thenThrow(new BusinessException(ErrorCode.TOPIC_NOT_FOUND));

        send("", BODY.formatted("A")).andExpect(status().isNotFound());
    }

    @Test
    void 잘못된_요청이면_AI를_부르지_않는다() throws Exception {
        send("", BODY.formatted("C")).andExpect(status().isBadRequest());
        verifyNoInteractions(judge);
    }

    private ResultActions send(String path, String body) throws Exception {
        return mvc.perform(post("/api/judgments/practice" + path)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
