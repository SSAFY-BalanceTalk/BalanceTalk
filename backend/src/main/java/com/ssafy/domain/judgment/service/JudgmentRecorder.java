package com.ssafy.domain.judgment.service;

import com.ssafy.domain.card.dto.CardCreateCommand;
import com.ssafy.domain.game.mapper.GameReviewMapper;
import com.ssafy.domain.card.service.CardService;
import com.ssafy.domain.judgment.mapper.JudgmentMapper;
import com.ssafy.domain.judgment.model.Judgment;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 판정 상태를 DB에 기록한다. AI 호출과 분리해서 트랜잭션을 짧게 유지한다. */
@Component
@RequiredArgsConstructor
public class JudgmentRecorder {

    private static final int MAX_ERROR_LENGTH = 500;

    private final JudgmentMapper judgmentMapper;
    private final CardService cardService;
    private final GameReviewMapper games;

    /** 처음이면 새로 만들고, 실패했던 판정이면 다시 시작한다. 이미 진행 중이거나 끝났으면 예외가 난다. */
    public void start(long gameId) {
        if (judgmentMapper.restartJudgment(gameId) == 1) {
            return;
        }
        try {
            judgmentMapper.createJudgment(gameId);
        } catch (DuplicateKeyException e) {
            throw new IllegalStateException("이미 진행 중이거나 완료된 판정입니다. gameId=" + gameId, e);
        }
    }

    /** 판정 결과와 승자 카드를 함께 저장한다. 하나라도 실패하면 둘 다 취소된다. */
    @Transactional
    public void complete(Judgment judgment, CardCreateCommand winnerCard) {
        // 판정 도중 퇴장으로 무효가 된 경기는 결과와 카드 모두 저장하지 않는다.
        if (games.finish(judgment.getGameId()) != 1) {
            throw new IllegalStateException("판정 대기 중인 경기가 아닙니다.");
        }
        if (judgmentMapper.completeJudgment(judgment) != 1) {
            throw new IllegalStateException("진행 중인 판정이 아닙니다. gameId=" + judgment.getGameId());
        }
        cardService.createWinnerCard(winnerCard);
    }

    public void fail(long gameId, String errorReason) {
        String reason = String.valueOf(errorReason);
        judgmentMapper.failJudgment(gameId,
                reason.length() > MAX_ERROR_LENGTH ? reason.substring(0, MAX_ERROR_LENGTH) : reason);
    }
}
