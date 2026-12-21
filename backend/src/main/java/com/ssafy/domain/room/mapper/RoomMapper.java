package com.ssafy.domain.room.mapper;

import com.ssafy.domain.room.dto.RoomSummaryResponse;
import com.ssafy.domain.room.model.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoomMapper {
    List<RoomSummaryResponse> findPublicRooms();

    Room findPublicRoom(@Param("roomId") long roomId);

    String lockActiveRoomStatus(@Param("roomId") long roomId);

    void closeRoom(@Param("roomId") long roomId);

    String lockPublicRoomStatus(@Param("roomId") long roomId);

    boolean topicExists(@Param("categoryId") long categoryId, @Param("topicId") long topicId);

    void insert(Room room);
}
