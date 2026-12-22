package com.ssafy.domain.game.mapper;

import com.ssafy.domain.game.dto.DebateMessage;
import com.ssafy.domain.game.dto.PlayerDebateData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface GameReviewMapper {
    record Topic(long topicId, String question, String assumptions, String sideA, String sideB) {}
    record Task(long gameId, long roomId, String status) {}

    Topic topic(long id);
    PlayerDebateData player(@Param("id") long id, @Param("side") String side);
    List<DebateMessage> messages(long id);
    List<Task> pending();
    String status(long id);
    long roomId(long id);
    int finish(long id);
    int fail(long id);
    List<Task> interrupted(java.time.Instant cutoff);
    int timeout(long id);
}
