package com.ssafy.domain.room.mapper;

import com.ssafy.domain.room.dto.RoomMemberResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoomMemberMapper {
    List<RoomMemberResponse> findMembers(@Param("roomId") long roomId);

    void deleteMember(@Param("roomId") long roomId, @Param("userId") long userId);

    void makeRemainingMemberHost(@Param("roomId") long roomId);

    List<Integer> findSeats(@Param("roomId") long roomId);

    void updateReady(@Param("roomId") long roomId, @Param("userId") long userId,
                     @Param("ready") boolean ready);

    void resetReady(@Param("roomId") long roomId);

    Long lockUser(@Param("userId") long userId);

    String findNickname(@Param("userId") long userId);

    Long findMembershipId(@Param("roomId") long roomId, @Param("userId") long userId);

    boolean isInAnyRoom(@Param("userId") long userId);

    void insert(@Param("roomId") long roomId, @Param("userId") long userId,
                @Param("seatNo") int seatNo, @Param("host") boolean host);
}
