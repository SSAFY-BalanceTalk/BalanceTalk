package com.ssafy.domain.room.mapper;

import com.ssafy.domain.room.model.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RoomMapper {
    boolean topicExists(@Param("categoryId") long categoryId, @Param("topicId") long topicId);

    void insert(Room room);
}
