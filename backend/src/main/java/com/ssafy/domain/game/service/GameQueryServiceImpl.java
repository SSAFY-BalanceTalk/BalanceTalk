package com.ssafy.domain.game.service;

import com.ssafy.domain.game.dto.GameJudgmentData;
import com.ssafy.domain.game.dto.StageData;
import com.ssafy.domain.game.mapper.GameReviewMapper;
import com.ssafy.domain.game.model.GameStage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GameQueryServiceImpl implements GameQueryService {
    private final GameReviewMapper mapper;

    @Override
    public StageData getStageData(long gameId, GameStage stage) {
        var data = getJudgmentData(gameId);
        var a = data.playerA();
        var b = data.playerB();
        return new StageData(gameId, stage, data.question(), data.assumptions(), data.sideALabel(), data.sideBLabel(),
                a.userId(), b.userId(),
                switch (stage) {
                    case OPENING -> a.openingArgument();
                    case CLOSING -> a.closingArgument();
                    case FREE_DEBATE -> null;
                },
                switch (stage) {
                    case OPENING -> b.openingArgument();
                    case CLOSING -> b.closingArgument();
                    case FREE_DEBATE -> null;
                },
                stage == GameStage.FREE_DEBATE ? data.messages() : List.of());
    }

    @Override
    public GameJudgmentData getJudgmentData(long gameId) {
        var topic = mapper.topic(gameId);
        var a = mapper.player(gameId, "A");
        var b = mapper.player(gameId, "B");
        if (topic == null || a == null || b == null) throw new IllegalStateException("경기 데이터가 없습니다.");
        return new GameJudgmentData(gameId, topic.topicId(), topic.question(), topic.assumptions(),
                topic.sideA(), topic.sideB(), a, b, mapper.messages(gameId));
    }
}
