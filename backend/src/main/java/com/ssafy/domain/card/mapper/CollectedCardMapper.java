package com.ssafy.domain.card.mapper;

import com.ssafy.domain.card.model.CollectedCard;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CollectedCardMapper {
    void createCard(CollectedCard card);
    List<CollectedCard> getCardsByUserId(long userId);
    boolean existsCardByGameId(long gameId);
}
