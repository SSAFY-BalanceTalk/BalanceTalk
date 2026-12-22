package com.ssafy.domain.game.model;

import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
public class Game {
    private Long id;
    private long roomId;
    private GameStage stage;
    private Instant endsAt;
}
