package com.ssafy.domain.judgment.service;

import com.ssafy.domain.game.dto.GameJudgmentData;
import com.ssafy.domain.game.dto.PlayerDebateData;
import com.ssafy.domain.judgment.client.dto.JudgmentResult;
import com.ssafy.domain.judgment.client.dto.JudgmentResult.KeyMoment;
import com.ssafy.domain.judgment.client.dto.PlayerEvaluation;
import com.ssafy.domain.judgment.client.dto.ScoreItem;
import com.ssafy.domain.judgment.client.dto.Scores;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** AI가 지어낸 메시지 ID를 판정 결과에서 지운다. */
@Component
public class MessageIdFilter {

    public JudgmentResult keepRealIds(JudgmentResult result, GameJudgmentData data) {
        Set<String> realIds = realIds(data);
        KeyMoment key = result.keyMoment();

        return new JudgmentResult(
                result.status(),
                result.errorReason(),
                filter(result.playerA(), realIds),
                filter(result.playerB(), realIds),
                key != null && realIds.contains(key.messageId()) ? key : null,
                result.judgmentSummary());
    }

    private Set<String> realIds(GameJudgmentData data) {
        Set<String> ids = new HashSet<>();
        data.messages().forEach(m -> ids.add(String.valueOf(m.messageId())));
        addArgumentIds(ids, "A", data.playerA());
        addArgumentIds(ids, "B", data.playerB());
        return ids;
    }

    private void addArgumentIds(Set<String> ids, String side, PlayerDebateData player) {
        if (isSubmitted(player.openingArgument())) {
            ids.add(side + "-OPENING");
        }
        if (isSubmitted(player.closingArgument())) {
            ids.add(side + "-CLOSING");
        }
    }

    private boolean isSubmitted(String argument) {
        return argument != null && !argument.isBlank();
    }

    private PlayerEvaluation filter(PlayerEvaluation player, Set<String> realIds) {
        Scores s = player.scores();
        Scores scores = new Scores(
                filter(s.logic(), realIds), filter(s.evidence(), realIds),
                filter(s.rebuttal(), realIds), filter(s.defense(), realIds),
                filter(s.consistency(), realIds), filter(s.persuasion(), realIds),
                filter(s.creativity(), realIds), filter(s.attitude(), realIds));

        String bestId = player.bestMessageId();
        return new PlayerEvaluation(scores, player.strength(), player.improvement(),
                bestId != null && realIds.contains(bestId) ? bestId : null);
    }

    private ScoreItem filter(ScoreItem item, Set<String> realIds) {
        List<String> ids = item.evidenceMessageIds() == null ? List.of()
                : item.evidenceMessageIds().stream()
                        .filter(id -> id != null && realIds.contains(id))
                        .toList();
        return new ScoreItem(item.reason(), item.score(), ids);
    }
}
