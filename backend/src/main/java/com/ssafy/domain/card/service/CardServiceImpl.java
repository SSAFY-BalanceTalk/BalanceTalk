package com.ssafy.domain.card.service;

import com.ssafy.domain.card.dto.CardCreateCommand;
import com.ssafy.domain.card.dto.CardResponse;
import com.ssafy.domain.card.mapper.CollectedCardMapper;
import com.ssafy.domain.card.model.CollectedCard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CardServiceImpl implements CardService {

    private final CollectedCardMapper collectedCardMapper;

    @Override
    public List<CardResponse> getMyCards(long userId) {
        return collectedCardMapper.getCardsByUserId(userId).stream()
                .map(CardResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public void createWinnerCard(CardCreateCommand command) {
        if (collectedCardMapper.existsCardByGameId(command.gameId())) {
            return;   // 판정 재시도 등으로 이미 만든 판이면 조용히 넘어감
        }
        collectedCardMapper.createCard(CollectedCard.from(command));
    }
}
