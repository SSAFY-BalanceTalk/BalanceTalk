package com.ssafy.domain.room.controller;

import com.ssafy.domain.room.dto.RoomCreateRequest;
import com.ssafy.domain.room.dto.RoomDetailResponse;
import com.ssafy.domain.room.dto.RoomResponse;
import com.ssafy.domain.room.dto.RoomSummaryResponse;
import com.ssafy.domain.room.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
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
        return roomService.listPublicRooms();
    }

    @GetMapping("/{roomId}")
    public RoomDetailResponse detail(@PathVariable("roomId") long roomId) {
        return roomService.getPublicRoom(roomId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@Valid @RequestBody RoomCreateRequest request, Principal principal) {
        return roomService.createPublicRoom(userId(principal), request);
    }

    private long userId(Principal principal) {
        try {
            if (principal != null) {
                long id = Long.parseLong(principal.getName());
                if (id > 0) {
                    return id;
                }
            }
        } catch (NumberFormatException ignored) {
            // The authenticated principal must identify a local user.
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "회원 인증이 필요합니다.");
    }
}
