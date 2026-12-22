package com.ssafy.domain.chat.mapper;

import com.ssafy.domain.chat.dto.ChatMessageResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ChatMapper {
    Long room(@Param("gameId") long gameId, @Param("userId") long userId);
    Long opponent(@Param("gameId") long gameId, @Param("userId") long userId);
    int insert(@Param("gameId") long gameId, @Param("userId") long userId,
               @Param("key") String key, @Param("content") String content);
    ChatMessageResponse find(@Param("gameId") long gameId, @Param("userId") long userId,
                             @Param("key") String key);
    List<ChatMessageResponse> history(@Param("gameId") long gameId);
}
