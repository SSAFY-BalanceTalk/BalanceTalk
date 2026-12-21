package com.ssafy.domain.room.service;

import com.ssafy.domain.room.dto.RoomCreateRequest;
import com.ssafy.domain.room.dto.RoomDetailResponse;
import com.ssafy.domain.room.dto.RoomMemberResponse;
import com.ssafy.domain.room.dto.RoomResponse;
import com.ssafy.domain.room.dto.RoomUpdateRequest;
import com.ssafy.domain.room.dto.RoomSummaryResponse;
import com.ssafy.domain.room.mapper.RoomMapper;
import com.ssafy.domain.room.mapper.RoomMemberMapper;
import com.ssafy.domain.room.model.Room;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {
    private final RoomMapper roomMapper;
    private final RoomMemberMapper memberMapper;

    public RoomServiceImpl(RoomMapper roomMapper, RoomMemberMapper memberMapper) {
        this.roomMapper = roomMapper;
        this.memberMapper = memberMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomSummaryResponse> listPublicRooms() {
        return roomMapper.findPublicRooms();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomDetailResponse getPublicRoom(long roomId) {
        Room room = roomMapper.findPublicRoom(roomId);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "공개방을 찾을 수 없습니다.");
        }
        return new RoomDetailResponse(room.getId(), room.getCategoryId(), room.getTitle(),
                room.getStatus(), room.getOpeningSeconds(), room.getDebateSeconds(),
                room.getClosingSeconds(), memberMapper.findMembers(roomId));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void updateSettings(long userId, long roomId, RoomUpdateRequest request) {
        List<RoomMemberResponse> members = lockWaitingRoomForMember(userId, roomId);
        if (members.stream().noneMatch(member -> member.userId() == userId && member.host())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "방장만 설정을 변경할 수 있습니다.");
        }
        validateTopic(request.categoryId(), request.selectedTopicId());

        // 동일한 요청이 재전송된 경우 참가자들의 준비 상태를 유지한다.
        if (request.equals(roomMapper.findSettings(roomId))) {
            return;
        }
        roomMapper.updateSettings(roomId, request);
        memberMapper.resetReady(roomId);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void updateReady(long userId, long roomId, boolean ready) {
        lockWaitingRoomForMember(userId, roomId);
        memberMapper.updateReady(roomId, userId, ready);
    }

    private List<RoomMemberResponse> lockWaitingRoomForMember(long userId, long roomId) {
        if (memberMapper.lockUser(userId) == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "등록된 회원이 필요합니다.");
        }
        String status = roomMapper.lockActiveRoomStatus(roomId);
        List<RoomMemberResponse> members = status == null ? List.of() : memberMapper.findMembers(roomId);
        if (members.stream().noneMatch(member -> member.userId() == userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "참여 중인 방을 찾을 수 없습니다.");
        }
        if (!"WAITING".equals(status)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "대기 중인 방에서만 요청할 수 있습니다.");
        }

        return members;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void leaveRoom(long userId, long roomId) {
        List<RoomMemberResponse> members = lockWaitingRoomForMember(userId, roomId);
        memberMapper.deleteMember(roomId, userId);
        if (members.size() == 1) {
            roomMapper.closeRoom(roomId);
        } else {
            // 2인 방이므로 남은 한 명이 방장이 되고 다시 준비해야 한다.
            memberMapper.makeRemainingMemberHost(roomId);
        }
    }

    // 방 잠금을 기다린 경우에도 직전 입장 트랜잭션이 확정한 좌석을 조회한다.
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public RoomDetailResponse joinPublicRoom(long userId, long roomId) {
        lockAvailableUser(userId);
        String status = roomMapper.lockPublicRoomStatus(roomId);
        if (status == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "공개방을 찾을 수 없습니다.");
        }
        if (!"WAITING".equals(status)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "대기 중인 방에만 입장할 수 있습니다.");
        }

        List<Integer> seats = memberMapper.findSeats(roomId);
        if (seats.size() >= 2) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "방 정원이 가득 찼습니다.");
        }
        if (seats.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "방장이 없는 방에는 입장할 수 없습니다.");
        }
        int seatNo = seats.contains(1) ? 2 : 1;
        memberMapper.insert(roomId, userId, seatNo, false);
        memberMapper.resetReady(roomId);
        return getPublicRoom(roomId);
    }

    @Override
    @Transactional
    public RoomResponse createPublicRoom(long userId, RoomCreateRequest request) {
        lockAvailableUser(userId);
        validateTopic(request.categoryId(), request.selectedTopicId());

        Room room = new Room();
        room.setCategoryId(request.categoryId());
        room.setSelectedTopicId(request.selectedTopicId());
        room.setTitle(request.title());
        room.setVisibility("PUBLIC");
        room.setStatus("WAITING");
        room.setOpeningSeconds(request.openingSeconds());
        room.setDebateSeconds(request.debateSeconds());
        room.setClosingSeconds(request.closingSeconds());
        roomMapper.insert(room);
        memberMapper.insert(room.getId(), userId, 1, true);

        String nickname = memberMapper.findNickname(userId);
        return new RoomResponse(room.getId(), userId, room.getCategoryId(), room.getSelectedTopicId(),
                room.getTitle(), room.getVisibility(), room.getStatus(), room.getOpeningSeconds(),
                room.getDebateSeconds(), room.getClosingSeconds(),
                List.of(new RoomMemberResponse(userId, nickname, 1, true, false)));
    }

    private void validateTopic(long categoryId, Long topicId) {
        // 랜덤 모드는 게임 시작 시 추첨하므로 지금은 후보가 있는지만 확인한다.
        if (!roomMapper.hasActiveTopic(categoryId, topicId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, topicId == null
                    ? "선택한 카테고리에 사용 가능한 주제가 없습니다."
                    : "선택한 카테고리에서 사용할 수 없는 주제입니다.");
        }
    }

    private void lockAvailableUser(long userId) {
        if (memberMapper.lockUser(userId) == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "등록된 회원이 필요합니다.");
        }
        if (memberMapper.isInAnyRoom(userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 참여 중인 방이 있습니다.");
        }
    }
}
