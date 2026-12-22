package com.ssafy.domain.argument.controller;

import com.ssafy.domain.argument.dto.ArgumentSubmitRequest;
import com.ssafy.domain.argument.service.ArgumentService;
import com.ssafy.domain.game.dto.GameResponse;
import com.ssafy.domain.game.model.GameStage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ArgumentController {
    private final ArgumentService arguments;

    @PostMapping("/api/rooms/{roomId}/games/{gameId}/stages/{stage}/arguments")
    public GameResponse submit(@PathVariable long roomId, @PathVariable long gameId,
                               @PathVariable GameStage stage, @AuthenticationPrincipal Long userId,
                               @Valid @RequestBody ArgumentSubmitRequest request) {
        return arguments.submit(roomId, gameId, userId, stage, request.content().strip());
    }
}
