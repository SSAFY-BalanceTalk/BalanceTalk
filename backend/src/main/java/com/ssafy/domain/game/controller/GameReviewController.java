package com.ssafy.domain.game.controller;

import com.ssafy.domain.chat.mapper.ChatMapper;
import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.judgment.client.dto.JudgmentResult;
import com.ssafy.domain.judgment.dto.JudgmentDetailResponse;
import com.ssafy.domain.judgment.dto.StageSummaryResponse;
import com.ssafy.domain.judgment.mapper.JudgmentMapper;
import com.ssafy.domain.judgment.mapper.StageSummaryMapper;
import com.ssafy.domain.judgment.model.JudgmentStatus;
import com.ssafy.domain.judgment.service.Verdict;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequiredArgsConstructor
public class GameReviewController {
    private final ChatMapper players;
    private final StageSummaryMapper summaries;
    private final JudgmentMapper judgments;
    private final JsonMapper json;

    public record Review(StageSummaryResponse summary, JudgmentDetailResponse result) {}

    @GetMapping("/api/games/{gameId}/review")
    public Review review(@PathVariable long gameId, @AuthenticationPrincipal Long userId) {
        if (players.room(gameId, userId) == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        var summary = summaries.getStageSummary(gameId, GameStage.FREE_DEBATE);
        var saved = judgments.getJudgmentByGameId(gameId);
        JudgmentDetailResponse result = null;
        if (saved != null && saved.getStatus() == JudgmentStatus.COMPLETED) {
            var detail = json.readValue(saved.getDetail(), JudgmentResult.class);
            result = JudgmentDetailResponse.from(new Verdict(saved.getWinnerSide(), saved.getScoreA(),
                    saved.getScoreB(), detail));
        }
        return new Review(summary == null ? null : StageSummaryResponse.from(summary), result);
    }
}
