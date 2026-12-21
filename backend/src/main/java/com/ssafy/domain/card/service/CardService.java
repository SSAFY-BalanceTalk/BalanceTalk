package com.ssafy.domain.card.service;

import com.ssafy.domain.card.dto.CardCreateCommand;
import com.ssafy.domain.card.dto.CardResponse;

import java.util.List;

public interface CardService {
    List<CardResponse> getMyCards(long userId);
    void createWinnerCard(CardCreateCommand command);   // 판정 서비스가 내부 호출
}