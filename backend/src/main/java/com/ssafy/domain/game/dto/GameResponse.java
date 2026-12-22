package com.ssafy.domain.game.dto;

import com.ssafy.domain.game.model.GameStage;
import java.time.Instant;

public record GameResponse(long gameId, long topicId, String question, String assumptions,
                           String sideA, String sideB, String mySide, GameStage stage,
                           Instant endsAt, Instant serverTime, String status,
                           boolean mySkip, boolean opponentSkip,
                           String myArgument, boolean opponentSubmitted,
                           String openingA, String openingB, String closingA, String closingB) {}
