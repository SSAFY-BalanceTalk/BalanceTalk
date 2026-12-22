package com.ssafy.domain.room.event;

public record RoomChanged(long roomId, boolean lobbyChanged) {}
