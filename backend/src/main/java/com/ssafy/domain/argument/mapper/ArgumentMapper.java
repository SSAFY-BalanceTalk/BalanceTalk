package com.ssafy.domain.argument.mapper;

import com.ssafy.domain.game.model.GameStage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ArgumentMapper {
    int insert(@Param("gameId") long gameId, @Param("userId") long userId,
               @Param("stage") GameStage stage, @Param("content") String content);
}
