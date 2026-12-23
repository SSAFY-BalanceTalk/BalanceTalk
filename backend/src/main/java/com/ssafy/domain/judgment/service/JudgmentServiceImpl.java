package com.ssafy.domain.judgment.service;

import com.ssafy.domain.card.dto.CardCreateCommand;
import com.ssafy.domain.game.dto.GameJudgmentData;
import com.ssafy.domain.game.dto.PlayerDebateData;
import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.game.service.GameQueryService;
import com.ssafy.domain.judgment.client.dto.DebateSummary;
import com.ssafy.domain.judgment.dto.JudgmentResponse;
import com.ssafy.domain.judgment.dto.StageSummaryResponse;
import com.ssafy.domain.judgment.mapper.JudgmentMapper;
import com.ssafy.domain.judgment.mapper.StageSummaryMapper;
import com.ssafy.domain.judgment.model.Judgment;
import com.ssafy.domain.judgment.model.JudgmentStatus;
import com.ssafy.domain.judgment.model.StageSummary;
import com.ssafy.domain.topic.mapper.CategoryMapper;
import com.ssafy.domain.topic.mapper.TopicMapper;
import com.ssafy.domain.topic.model.Topic;
import com.ssafy.domain.user.mapper.UserMapper;
import com.ssafy.domain.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

/** AI 호출이 오래 걸리므로 이 클래스에는 @Transactional을 붙이지 않는다. */
@Service
@RequiredArgsConstructor
public class JudgmentServiceImpl implements JudgmentService {

    private final GameQueryService gameQueryService;
    private final DebateSummarizer debateSummarizer;
    private final DebateJudge debateJudge;
    private final JudgmentRecorder judgmentRecorder;
    private final JudgmentMapper judgmentMapper;
    private final StageSummaryMapper stageSummaryMapper;
    private final CategoryMapper categoryMapper;
    private final TopicMapper topicMapper;
    private final UserMapper userMapper;
    private final JsonMapper jsonMapper;

    @Override
    public StageSummaryResponse summarizeStage(long gameId, GameStage stage) {
        if (stage != GameStage.FREE_DEBATE) {
            throw new IllegalArgumentException("자유토론만 요약할 수 있습니다. stage=" + stage);
        }

        StageSummary saved = stageSummaryMapper.getStageSummary(gameId, stage);
        if (saved != null) {
            return StageSummaryResponse.from(saved);
        }

        DebateSummary result = debateSummarizer.summarize(gameQueryService.getStageData(gameId, stage));
        StageSummary summary = StageSummary.of(gameId, stage, result.summaryA(), result.summaryB());
        stageSummaryMapper.saveStageSummary(summary);
        return StageSummaryResponse.from(summary);
    }

    @Override
    public JudgmentResponse judge(long gameId) {
        Judgment saved = judgmentMapper.getJudgmentByGameId(gameId);
        if (saved != null && saved.getStatus() == JudgmentStatus.COMPLETED) {
            return JudgmentResponse.from(saved);
        }

        judgmentRecorder.start(gameId);
        try {
            GameJudgmentData data = gameQueryService.getJudgmentData(gameId);
            Verdict verdict = debateJudge.judge(data);

            Judgment judgment = toJudgment(data, verdict);
            judgmentRecorder.complete(judgment, toWinnerCard(data, verdict));
            return JudgmentResponse.from(judgment);
        } catch (RuntimeException e) {
            judgmentRecorder.fail(gameId, e.getMessage());
            throw e;
        }
    }

    private Judgment toJudgment(GameJudgmentData data, Verdict verdict) {
        return Judgment.completed(
                data.gameId(),
                verdict.winnerSide(),
                winner(data, verdict).userId(),
                verdict.scoreA(),
                verdict.scoreB(),
                verdict.result().judgmentSummary(),
                jsonMapper.writeValueAsString(verdict.result()));
    }

    private CardCreateCommand toWinnerCard(GameJudgmentData data, Verdict verdict) {
        boolean aWon = "A".equals(verdict.winnerSide());
        PlayerDebateData winner = winner(data, verdict);
        PlayerDebateData loser = aWon ? data.playerB() : data.playerA();
        String categoryName = categoryMapper.getCategoryNameByTopicId(data.topicId())
                .orElseThrow(() -> new IllegalStateException("주제의 카테고리를 찾을 수 없습니다."));

        return new CardCreateCommand(
                winner.userId(),
                data.gameId(),
                data.topicId(),
                categoryName,
                data.question(),
                aWon ? data.sideALabel() : data.sideBLabel(),
                aWon ? data.sideBLabel() : data.sideALabel(),
                userMapper.getUserById(loser.userId()).map(User::getNickname).orElse(null),
                winnerImageUrl(data.topicId(), aWon),
                verdict.winnerScore(),
                winner.openingArgument(),
                winnerSummary(data.gameId(), aWon),
                winner.closingArgument());
    }

    /** 이미지가 없거나 경기 중에 주제가 삭제됐으면 null. 카드는 그대로 만든다. */
    private String winnerImageUrl(long topicId, boolean aWon) {
        return topicMapper.getTopicById(topicId)
                .map(aWon ? Topic::getSideAImageUrl : Topic::getSideBImageUrl)
                .orElse(null);
    }

    /** 자유토론 요약에 실패했던 경기면 null */
    private String winnerSummary(long gameId, boolean aWon) {
        StageSummary summary = stageSummaryMapper.getStageSummary(gameId, GameStage.FREE_DEBATE);
        if (summary == null) {
            return null;
        }
        return aWon ? summary.getSummaryA() : summary.getSummaryB();
    }

    private PlayerDebateData winner(GameJudgmentData data, Verdict verdict) {
        return "A".equals(verdict.winnerSide()) ? data.playerA() : data.playerB();
    }
}
