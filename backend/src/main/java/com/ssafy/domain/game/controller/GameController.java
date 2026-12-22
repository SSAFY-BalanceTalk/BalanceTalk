package com.ssafy.domain.game.controller;

import com.ssafy.domain.game.dto.GameResponse;
import com.ssafy.domain.game.model.GameStage;
import com.ssafy.domain.game.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rooms/{roomId}/games")
public class GameController {
    private final GameService games;

    @PostMapping
    public GameResponse start(@PathVariable long roomId, @AuthenticationPrincipal Long userId) {
        return games.start(roomId, userId);
    }

    @GetMapping("/current")
    public GameResponse current(@PathVariable long roomId, @AuthenticationPrincipal Long userId) {
        return games.current(roomId, userId);
    }

    @PutMapping("/{gameId}/stages/{stage}/skip")
    public GameResponse vote(@PathVariable long roomId, @PathVariable long gameId,
                             @PathVariable GameStage stage, @RequestParam boolean agreed,
                             @AuthenticationPrincipal Long userId) {
        return games.vote(roomId, gameId, userId, stage, agreed);
    }

    @DeleteMapping("/{gameId}/players/me")
    public void leave(@PathVariable long roomId, @PathVariable long gameId, @AuthenticationPrincipal Long userId) {
        games.leave(roomId, gameId, userId);
    }
}
