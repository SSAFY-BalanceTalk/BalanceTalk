package com.ssafy.domain.room.service;

import com.ssafy.domain.room.dto.MyRoomResponse;
import com.ssafy.domain.room.dto.RoomAccessRequest;
import com.ssafy.domain.room.dto.RoomCreateRequest;
import com.ssafy.domain.room.dto.RoomDetailResponse;
import com.ssafy.domain.room.dto.RoomResponse;
import com.ssafy.domain.room.dto.RoomUpdateRequest;
import com.ssafy.domain.room.dto.RoomSummaryResponse;

import java.util.List;

public interface RoomService {
    List<RoomSummaryResponse> listRooms();

    MyRoomResponse myRoom(long userId);

    RoomDetailResponse getRoom(long roomId, Long userId);

    RoomSummaryResponse findInvite(String code);

    String inviteCode(long userId, long roomId);

    void updateAccess(long userId, long roomId, RoomAccessRequest request);

    void updateSettings(long userId, long roomId, RoomUpdateRequest request);

    void updateReady(long userId, long roomId, boolean ready);

    void leaveIfDisconnected(long userId, long roomId, long membershipId);

    void leaveGame(long userId, long roomId, long gameId);

    void leaveRoom(long userId, long roomId);

    RoomDetailResponse joinRoom(long userId, long roomId, String password);

    RoomResponse createRoom(long userId, RoomCreateRequest request);
}
