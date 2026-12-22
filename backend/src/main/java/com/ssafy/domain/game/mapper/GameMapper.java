package com.ssafy.domain.game.mapper;

import com.ssafy.domain.game.dto.GameResponse;
import com.ssafy.domain.game.model.Game;
import com.ssafy.domain.game.model.StageTimer;
import java.util.List;
import java.time.Instant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface GameMapper {
    Instant serverTime();
    List<Long> expiredRooms();
    StageTimer timer(@Param("roomId") long roomId);
    int insert(Game game);
    void addPlayers(@Param("id") long id, @Param("a") long a, @Param("b") long b);
    GameResponse current(@Param("roomId") long roomId, @Param("userId") long userId);
    void setRoomStatus(@Param("roomId") long roomId, @Param("status") String status);
    void vote(@Param("id") long id, @Param("userId") long userId, @Param("agreed") boolean agreed);
    void resetVotes(@Param("id") long id);
    void advance(@Param("id") long id, @Param("stage") com.ssafy.domain.game.model.GameStage stage,
                 @Param("status") String status, @Param("end") java.time.Instant end);
    record ExitGame(long id, String status) {}
    ExitGame lockLatestForPlayer(@Param("roomId") long roomId, @Param("userId") long userId);
    int cancel(@Param("roomId") long roomId, @Param("id") long id);
}
