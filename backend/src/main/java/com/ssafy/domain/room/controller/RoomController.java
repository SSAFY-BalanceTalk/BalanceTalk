package com.ssafy.domain.room.controller;

import com.ssafy.domain.room.dto.MyRoomResponse;
import com.ssafy.domain.room.dto.RoomAccessRequest;
import com.ssafy.domain.room.dto.RoomCreateRequest;
import com.ssafy.domain.room.dto.RoomDetailResponse;
import com.ssafy.domain.room.dto.RoomJoinRequest;
import com.ssafy.domain.room.dto.RoomReadyRequest;
import com.ssafy.domain.room.dto.RoomResponse;
import com.ssafy.domain.room.dto.RoomUpdateRequest;
import com.ssafy.domain.room.dto.RoomSummaryResponse;
import com.ssafy.domain.room.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public List<RoomSummaryResponse> list() {
        return roomService.listRooms();
    }

    @GetMapping("/me")
    public MyRoomResponse myRoom(@AuthenticationPrincipal Long userId) {
        return roomService.myRoom(requireUserId(userId));
    }

    @GetMapping("/{roomId}")
    public RoomDetailResponse detail(@PathVariable("roomId") long roomId, @AuthenticationPrincipal Long userId) {
        return roomService.getRoom(roomId, userId);
    }

    @GetMapping("/invites/{code}")
    public RoomSummaryResponse findInvite(@PathVariable("code") String code) {
        return roomService.findInvite(code);
    }

    @PostMapping("/{roomId}/invite-code")
    public String inviteCode(@PathVariable("roomId") long roomId, @AuthenticationPrincipal Long userId) {
        return roomService.inviteCode(requireUserId(userId), roomId);
    }

    @PutMapping("/{roomId}/access")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAccess(@PathVariable("roomId") long roomId, @AuthenticationPrincipal Long userId,
                             @RequestBody RoomAccessRequest request) {
        roomService.updateAccess(requireUserId(userId), roomId, request);
    }

    @PutMapping("/{roomId}/settings")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateSettings(@PathVariable("roomId") long roomId,
                               @AuthenticationPrincipal Long userId,
                               @Valid @RequestBody RoomUpdateRequest request) {
        roomService.updateSettings(requireUserId(userId), roomId, request);
    }

    @PutMapping("/{roomId}/members/me/ready")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateReady(@PathVariable("roomId") long roomId,
                            @AuthenticationPrincipal Long userId,
                            @Valid @RequestBody RoomReadyRequest request) {
        roomService.updateReady(requireUserId(userId), roomId, request.ready());
    }

    @DeleteMapping("/{roomId}/members/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leave(@PathVariable("roomId") long roomId, @AuthenticationPrincipal Long userId) {
        roomService.leaveRoom(requireUserId(userId), roomId);
    }

    @PostMapping("/{roomId}/join")
    public RoomDetailResponse join(@PathVariable("roomId") long roomId, @AuthenticationPrincipal Long userId,
                                 @RequestBody(required = false) RoomJoinRequest request) {
        return roomService.joinRoom(requireUserId(userId), roomId, request == null ? null : request.password());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@Valid @RequestBody RoomCreateRequest request, @AuthenticationPrincipal Long userId) {
        return roomService.createRoom(requireUserId(userId), request);
    }

    private long requireUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "회원 인증이 필요합니다.");
        }
        return userId;
    }
}
