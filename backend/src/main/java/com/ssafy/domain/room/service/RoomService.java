package com.ssafy.domain.room.service;

import com.ssafy.domain.room.dto.RoomCreateRequest;
import com.ssafy.domain.room.dto.RoomDetailResponse;
import com.ssafy.domain.room.dto.RoomResponse;
import com.ssafy.domain.room.dto.RoomUpdateRequest;
import com.ssafy.domain.room.dto.RoomSummaryResponse;

import java.util.List;

public interface RoomService {
    List<RoomSummaryResponse> listPublicRooms();

    RoomDetailResponse getPublicRoom(long roomId);

    void updateSettings(long userId, long roomId, RoomUpdateRequest request);

    void updateReady(long userId, long roomId, boolean ready);

    void leaveRoom(long userId, long roomId);

    RoomDetailResponse joinPublicRoom(long userId, long roomId);

    RoomResponse createPublicRoom(long userId, RoomCreateRequest request);
}
