package com.ssafy.domain.judgment.service;

import com.ssafy.domain.card.dto.CardCreateCommand;
import com.ssafy.domain.game.dto.GameJudgmentData;
import com.ssafy.domain.game.dto.PlayerDebateData;
import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.game.service.GameQueryService;
import com.ssafy.domain.judgment.client.dto.DebateSummary;
import com.ssafy.domain.judgment.client.dto.JudgmentResult;
import com.ssafy.domain.judgment.dto.JudgmentResponse;
import com.ssafy.domain.judgment.mapper.JudgmentMapper;
import com.ssafy.domain.judgment.mapper.StageSummaryMapper;
import com.ssafy.domain.judgment.model.Judgment;
import com.ssafy.domain.judgment.model.StageSummary;
import com.ssafy.domain.topic.mapper.CategoryMapper;
import com.ssafy.domain.topic.mapper.TopicMapper;
import com.ssafy.domain.topic.model.Topic;
import com.ssafy.domain.user.mapper.UserMapper;
import com.ssafy.domain.user.model.User;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** 흐름만 확인하는 단위 테스트. AI와 DB는 모두 가짜다. */
class JudgmentServiceImplTest {

    private static final long GAME_ID = 100L;

    private final GameQueryService gameQueryService = mock(GameQueryService.class);
    private final DebateSummarizer debateSummarizer = mock(DebateSummarizer.class);
    private final DebateJudge debateJudge = mock(DebateJudge.class);
    private final JudgmentRecorder recorder = mock(JudgmentRecorder.class);
    private final JudgmentMapper judgmentMapper = mock(JudgmentMapper.class);
    private final StageSummaryMapper stageSummaryMapper = mock(StageSummaryMapper.class);
    private final CategoryMapper categoryMapper = mock(CategoryMapper.class);
    private final TopicMapper topicMapper = mock(TopicMapper.class);
    private final UserMapper userMapper = mock(UserMapper.class);

    private final JudgmentService service = new JudgmentServiceImpl(gameQueryService, debateSummarizer, debateJudge,
            recorder, judgmentMapper, stageSummaryMapper, categoryMapper, topicMapper, userMapper,
            JsonMapper.builder().build());

    private final GameJudgmentData data = new GameJudgmentData(GAME_ID, 5L, "어느 계절?", null, "여름", "겨울",
            new PlayerDebateData(10L, "A 입론", "A 최후 변론"),
            new PlayerDebateData(20L, "B 입론", "B 최후 변론"),
            List.of());
    private final Verdict bWins = new Verdict("B", 70, 71,
            new JudgmentResult(JudgmentResult.Status.SUCCESS, null, null, null, null, "종합 평가"));

    @Test
    void 판정이_끝나면_승자의_내용으로_카드를_만든다() {
        when(gameQueryService.getJudgmentData(GAME_ID)).thenReturn(data);
        when(debateJudge.judge(data)).thenReturn(bWins);
        when(categoryMapper.getCategoryNameByTopicId(5L)).thenReturn(Optional.of("일상"));
        Topic topic = mock(Topic.class);
        when(topic.getSideBImageUrl()).thenReturn("/cards/daily-1-b.webp");
        when(topicMapper.getTopicById(5L)).thenReturn(Optional.of(topic));
        User loser = new User();
        loser.setNickname("여름사람");
        when(userMapper.getUserById(10L)).thenReturn(Optional.of(loser));
        when(stageSummaryMapper.getStageSummary(GAME_ID, GameStage.FREE_DEBATE))
                .thenReturn(StageSummary.of(GAME_ID, GameStage.FREE_DEBATE, "A 요약", "B 요약"));

        JudgmentResponse response = service.judge(GAME_ID);

        assertThat(response).isEqualTo(new JudgmentResponse(GAME_ID, "B", 70, 71, "종합 평가"));
        ArgumentCaptor<CardCreateCommand> card = ArgumentCaptor.forClass(CardCreateCommand.class);
        verify(recorder).complete(any(Judgment.class), card.capture());
        assertThat(card.getValue()).isEqualTo(new CardCreateCommand(20L, GAME_ID, 5L, "일상", "어느 계절?",
                "겨울", "여름", "여름사람", "/cards/daily-1-b.webp", 71, "B 입론", "B 요약", "B 최후 변론"));
    }

    @Test
    void 이미_끝난_판정은_저장된_결과를_돌려준다() {
        when(judgmentMapper.getJudgmentByGameId(GAME_ID))
                .thenReturn(Judgment.completed(GAME_ID, "A", 10L, 80, 60, "저장된 평가", "{}"));

        assertThat(service.judge(GAME_ID).reason()).isEqualTo("저장된 평가");
        verifyNoInteractions(debateJudge, recorder);
    }

    @Test
    void AI가_실패하면_FAILED로_기록하고_예외를_던진다() {
        when(gameQueryService.getJudgmentData(GAME_ID)).thenReturn(data);
        when(debateJudge.judge(data)).thenThrow(new IllegalStateException("AI 오류"));

        assertThatThrownBy(() -> service.judge(GAME_ID)).hasMessage("AI 오류");
        verify(recorder).fail(GAME_ID, "AI 오류");
        verify(recorder, never()).complete(any(), any());
    }

    @Test
    void 자유토론_요약을_저장하고_돌려준다() {
        when(debateSummarizer.summarize(any())).thenReturn(new DebateSummary("A 요약", "B 요약"));

        assertThat(service.summarizeStage(GAME_ID, GameStage.FREE_DEBATE).summaryB()).isEqualTo("B 요약");
        verify(stageSummaryMapper).saveStageSummary(any(StageSummary.class));
    }

    @Test
    void 자유토론이_아닌_단계는_요약하지_않는다() {
        assertThatThrownBy(() -> service.summarizeStage(GAME_ID, GameStage.OPENING))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(debateSummarizer);
    }
}
