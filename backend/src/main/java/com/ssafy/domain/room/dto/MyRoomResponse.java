package com.ssafy.domain.room.dto;

public record MyRoomResponse(RoomDetailResponse room, String visibility,
                             Long selectedTopicId, String inviteCode) {}
