package com.ssafy.domain.room.service;

import com.ssafy.domain.game.mapper.GameMapper;
import com.ssafy.domain.room.dto.MyRoomResponse;
import com.ssafy.domain.room.dto.RoomAccessRequest;
import com.ssafy.domain.room.dto.RoomCreateRequest;
import com.ssafy.domain.room.dto.RoomDetailResponse;
import com.ssafy.domain.room.dto.RoomMemberResponse;
import com.ssafy.domain.room.dto.RoomResponse;
import com.ssafy.domain.room.dto.RoomUpdateRequest;
import com.ssafy.domain.room.dto.RoomSummaryResponse;
import com.ssafy.domain.room.event.RoomChanged;
import com.ssafy.domain.room.mapper.RoomMapper;
import com.ssafy.domain.room.mapper.RoomMemberMapper;
import com.ssafy.domain.room.model.Room;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private final GameMapper games;
    private final RoomMapper roomMapper;
    private final RoomMemberMapper memberMapper;

    private final ApplicationEventPublisher events;

    public RoomServiceImpl(RoomMapper roomMapper, RoomMemberMapper memberMapper,
                           GameMapper games, ApplicationEventPublisher events) {
        this.games = games;
        this.events = events;
        this.roomMapper = roomMapper;
        this.memberMapper = memberMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomSummaryResponse> listRooms() {
        return roomMapper.findRooms(null);
    }

    @Override
    @Transactional(readOnly = true)
    public MyRoomResponse myRoom(long userId) {
        Room room = roomMapper.findMemberRoom(userId);
        if (room == null) {
            return null;
        }
        RoomDetailResponse detail = new RoomDetailResponse(room.getId(), room.getCategoryId(), room.getTitle(),
                room.getStatus(), room.getOpeningSeconds(), room.getDebateSeconds(), room.getClosingSeconds(),
                memberMapper.findMembers(room.getId()));
        return new MyRoomResponse(detail, room.getVisibility(), room.getSelectedTopicId(), room.getInviteCode());
    }

    @Override
    @Transactional(readOnly = true)
    public RoomDetailResponse getRoom(long roomId, Long userId) {
        Room room = roomMapper.findRoom(roomId);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "방을 찾을 수 없습니다.");
        }
        List<RoomMemberResponse> members = memberMapper.findMembers(roomId);
        if ("PRIVATE".equals(room.getVisibility()) && members.stream().noneMatch(m -> m.userId().equals(userId))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "방을 찾을 수 없습니다.");
        }
        return new RoomDetailResponse(room.getId(), room.getCategoryId(), room.getTitle(),
                room.getStatus(), room.getOpeningSeconds(), room.getDebateSeconds(),
                room.getClosingSeconds(), members);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void updateSettings(long userId, long roomId, RoomUpdateRequest request) {
        requireWaitingHost(userId, roomId);
        validateTopic(request.categoryId(), request.selectedTopicId());

        // 동일한 요청이 재전송된 경우 참가자들의 준비 상태를 유지한다.
        if (request.equals(roomMapper.findSettings(roomId))) {
            return;
        }
        roomMapper.updateSettings(roomId, request);
        memberMapper.resetReady(roomId);
        events.publishEvent(new RoomChanged(roomId, true));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void updateReady(long userId, long roomId, boolean ready) {
        lockWaitingRoomForMember(userId, roomId);
        memberMapper.updateReady(roomId, userId, ready);
        events.publishEvent(new RoomChanged(roomId, false));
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
        removeMember(userId, roomId, members);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void leaveIfDisconnected(long userId, long roomId, long membershipId) {
        if (memberMapper.lockUser(userId) == null) return;
        String status = roomMapper.lockActiveRoomStatus(roomId);
        // 퇴장 후 재입장한 회원에게 이전 세션의 종료 이벤트를 적용하지 않는다.
        if (status == null || !Long.valueOf(membershipId).equals(memberMapper.findMembershipId(roomId, userId))) {
            return;
        }
        var members = memberMapper.findMembers(roomId);
        if ("WAITING".equals(status)) {
            removeMember(userId, roomId, members);
        } else if ("PLAYING".equals(status)) {
            removePlayer(userId, roomId, null, members);
        }
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void leaveGame(long userId, long roomId, long gameId) {
        // 퇴장 요청 직전에 판정이 끝나 방이 대기 상태로 돌아왔어도 해당 경기의 퇴장으로 처리한다.
        if (memberMapper.lockUser(userId) == null || roomMapper.lockActiveRoomStatus(roomId) == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        var members = memberMapper.findMembers(roomId);
        if (members.stream().noneMatch(member -> member.userId() == userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (!removePlayer(userId, roomId, gameId, members)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    private boolean removePlayer(long userId, long roomId, Long requestedGameId, List<RoomMemberResponse> members) {
        // 회원 → 방 → 경기 순으로 잠근다. 판정 저장이 먼저 완료됐다면 결과는 유지한다.
        var game = games.lockLatestForPlayer(roomId, userId);
        if (game == null || (requestedGameId != null && requestedGameId != game.id())) return false;
        switch (game.status()) {
            case "PLAYING", "JUDGING" -> {
                if (games.cancel(roomId, game.id()) != 1) return false;
                games.setRoomStatus(roomId, "WAITING");
            }
            case "FINISHED", "JUDGMENT_FAILED" -> {
                // 남은 참가자는 결과 화면을 계속 볼 수 있다.
            }
            default -> { return false; }
        }
        removeMember(userId, roomId, members);
        return true;
    }

    private void removeMember(long userId, long roomId, List<RoomMemberResponse> members) {
        memberMapper.deleteMember(roomId, userId);
        if (members.size() == 1) {
            roomMapper.closeRoom(roomId);
        } else {
            // 2인 방이므로 남은 한 명이 방장이 되고 다시 준비해야 한다.
            memberMapper.makeRemainingMemberHost(roomId);
        }
        events.publishEvent(new RoomChanged(roomId, true));
    }

    // 방 잠금을 기다린 경우에도 직전 입장 트랜잭션이 확정한 좌석을 조회한다.
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public RoomDetailResponse joinRoom(long userId, long roomId, String password) {
        lockAvailableUser(userId);
        String status = roomMapper.lockActiveRoomStatus(roomId);
        if (status == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "방을 찾을 수 없습니다.");
        }
        if (!"WAITING".equals(status)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "대기 중인 방에만 입장할 수 있습니다.");
        }

        Room room = roomMapper.findRoom(roomId);
        if (room == null || ("PRIVATE".equals(room.getVisibility()) && room.getPasswordHash() == null)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "입장 가능한 방이 아닙니다.");
        }
        if ("PRIVATE".equals(room.getVisibility()) && (!validPassword(password)
                || !encoder.matches(password, room.getPasswordHash()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "방 비밀번호를 확인해 주세요.");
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
        events.publishEvent(new RoomChanged(roomId, true));
        return getRoom(roomId, userId);
    }

    @Override
    @Transactional
    public RoomResponse createRoom(long userId, RoomCreateRequest request) {
        lockAvailableUser(userId);
        validateTopic(request.categoryId(), request.selectedTopicId());

        Room room = new Room();
        room.setCategoryId(request.categoryId());
        room.setSelectedTopicId(request.selectedTopicId());
        room.setTitle(request.title());
        room.setVisibility(request.visibility());
        room.setPasswordHash(passwordHash(request.visibility(), request.password()));
        room.setStatus("WAITING");
        room.setOpeningSeconds(request.openingSeconds());
        room.setDebateSeconds(request.debateSeconds());
        room.setClosingSeconds(request.closingSeconds());
        roomMapper.insert(room);
        String code = issueCode(room.getId());
        memberMapper.insert(room.getId(), userId, 1, true);
        events.publishEvent(new RoomChanged(room.getId(), true));

        String nickname = memberMapper.findNickname(userId);
        return new RoomResponse(room.getId(), userId, room.getCategoryId(), room.getSelectedTopicId(),
                room.getTitle(), room.getVisibility(), code, room.getStatus(), room.getOpeningSeconds(),
                room.getDebateSeconds(), room.getClosingSeconds(),
                List.of(new RoomMemberResponse(userId, nickname, 1, true, false)));
    }

    private void requireWaitingHost(long userId, long roomId) {
        List<RoomMemberResponse> members = lockWaitingRoomForMember(userId, roomId);
        if (members.stream().noneMatch(member -> member.userId() == userId && member.host())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "방장만 설정을 변경할 수 있습니다.");
        }
    }

    @Override
    public RoomSummaryResponse findInvite(String code) {
        String normalized = code.strip().toUpperCase(Locale.ROOT);
        if (normalized.matches("[A-Z0-9]{6}")) {
            List<RoomSummaryResponse> rooms = roomMapper.findRooms(normalized);
            if (!rooms.isEmpty()) {
                return rooms.getFirst();
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "유효하지 않은 초대 코드입니다.");
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public String inviteCode(long userId, long roomId) {
        requireWaitingHost(userId, roomId);
        String code = issueCode(roomId);
        events.publishEvent(new RoomChanged(roomId, false));
        return code;
    }

    private String issueCode(long roomId) {
        String previous = roomMapper.findRoom(roomId).getInviteCode();
        for (int attempt = 0; attempt < 5; attempt++) {
            StringBuilder code = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
            }
            if (code.toString().equals(previous)) {
                continue;
            }
            try {
                roomMapper.setInviteCode(roomId, code.toString());
                return code.toString();
            } catch (DuplicateKeyException collision) {
                // UNIQUE 제약으로 동시 발급 충돌을 확인하고 새 코드를 시도한다.
            }
        }
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "초대 코드를 발급하지 못했습니다.");
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void updateAccess(long userId, long roomId, RoomAccessRequest request) {
        requireWaitingHost(userId, roomId);
        Room room = roomMapper.findRoom(roomId);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        String hash = passwordHash(request.visibility(), request.password());
        if (room.getVisibility().equals(request.visibility()) && (hash == null
                || (room.getPasswordHash() != null && encoder.matches(request.password(), room.getPasswordHash())))) {
            return;
        }
        roomMapper.updateAccess(roomId, request.visibility(), hash);
        memberMapper.resetReady(roomId);
        events.publishEvent(new RoomChanged(roomId, true));
    }

    private boolean validPassword(String password) {
        return password != null && password.strip().length() >= 4
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    private String passwordHash(String visibility, String password) {
        if ("PUBLIC".equals(visibility) && (password == null || password.isEmpty())) {
            return null;
        }
        if (!"PRIVATE".equals(visibility) || !validPassword(password)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "공개 설정과 비밀번호를 확인해 주세요.");
        }
        return encoder.encode(password);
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
