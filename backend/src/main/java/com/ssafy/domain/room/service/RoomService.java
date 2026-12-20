package com.ssafy.domain.room.service;

import com.ssafy.domain.room.dto.RoomCreateRequest;
import com.ssafy.domain.room.dto.RoomResponse;

public interface RoomService {
    RoomResponse createPublicRoom(long userId, RoomCreateRequest request);
}
