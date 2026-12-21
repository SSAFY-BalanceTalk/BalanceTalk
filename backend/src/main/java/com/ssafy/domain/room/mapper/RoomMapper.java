package com.ssafy.domain.room.mapper;

import com.ssafy.domain.room.dto.RoomUpdateRequest;
import com.ssafy.domain.room.dto.RoomSummaryResponse;
import com.ssafy.domain.room.model.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoomMapper {
    List<RoomSummaryResponse> findRooms(@Param("code") String code);

    Room findMemberRoom(@Param("userId") long userId);

    Room findRoom(@Param("roomId") long roomId);

    String lockActiveRoomStatus(@Param("roomId") long roomId);

    RoomUpdateRequest findSettings(@Param("roomId") long roomId);

    void updateSettings(@Param("roomId") long roomId, @Param("settings") RoomUpdateRequest settings);

    void closeRoom(@Param("roomId") long roomId);

    void updateAccess(@Param("roomId") long roomId, @Param("visibility") String visibility,
                      @Param("hash") String hash);

    void setInviteCode(@Param("roomId") long roomId, @Param("code") String code);

    boolean hasActiveTopic(@Param("categoryId") long categoryId, @Param("topicId") Long topicId);

    void insert(Room room);
}
