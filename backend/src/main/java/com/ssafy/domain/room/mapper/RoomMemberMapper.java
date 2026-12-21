package com.ssafy.domain.room.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RoomMemberMapper {
    Long lockUser(@Param("userId") long userId);

    String findNickname(@Param("userId") long userId);

    boolean isInAnyRoom(@Param("userId") long userId);

    void insert(@Param("roomId") long roomId, @Param("userId") long userId,
                @Param("seatNo") int seatNo, @Param("host") boolean host);
}
