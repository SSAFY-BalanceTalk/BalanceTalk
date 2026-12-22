package com.ssafy.domain.judgment.controller;

import com.ssafy.domain.judgment.client.dto.DebateSummary;
import com.ssafy.domain.judgment.dto.JudgmentDetailResponse;
import com.ssafy.domain.judgment.dto.PracticeDebateRequest;
import com.ssafy.domain.judgment.service.DebateJudge;
import com.ssafy.domain.judgment.service.DebateSummarizer;
import com.ssafy.domain.topic.dto.TopicResponse;
import com.ssafy.domain.topic.service.TopicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Supplier;

/**
 * AI 판정 연습용 API. 실제 경기와 같은 AI 요약·판정을 쓰지만 DB에 저장하지 않고 카드도 주지 않는다.
 * 토론 내용을 클라이언트가 보내므로 실제 경기 판정에는 쓰면 안 된다.
 * 부를 때마다 AI 비용이 들어서 judgment.practice-enabled로 끌 수 있다.
 */
@Slf4j
@RestController
@RequestMapping("/api/judgments/practice")
@ConditionalOnProperty("judgment.practice-enabled")
@RequiredArgsConstructor
public class PracticeJudgmentController {

    private final TopicService topicService;
    private final DebateSummarizer debateSummarizer;
    private final DebateJudge debateJudge;

    @PostMapping("/summary")
    public DebateSummary summarize(@Valid @RequestBody PracticeDebateRequest request) {
        TopicResponse topic = getTopic(request);
        return callAi(() -> debateSummarizer.summarize(request.toStageData(topic)));
    }

    @PostMapping
    public JudgmentDetailResponse judge(@Valid @RequestBody PracticeDebateRequest request) {
        TopicResponse topic = getTopic(request);
        return callAi(() -> JudgmentDetailResponse.from(debateJudge.judge(request.toJudgmentData(topic))));
    }

    private TopicResponse getTopic(PracticeDebateRequest request) {
        try {
            return topicService.getTopic(request.topicId());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "주제를 찾을 수 없습니다.", e);
        }
    }

    /** AI 쪽 실패는 우리 서버 오류(500)와 구분해서 502로 응답한다. */
    private <T> T callAi(Supplier<T> call) {
        try {
            return call.get();
        } catch (RuntimeException e) {
            log.warn("연습 판정 AI 호출 실패", e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI 응답을 받지 못했습니다.", e);
        }
    }
}
