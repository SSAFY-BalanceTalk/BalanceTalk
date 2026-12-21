package com.ssafy.domain.room.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Room {
    private Long id;
    private Long categoryId;
    private Long selectedTopicId;
    private String title;
    private String visibility;
    private String passwordHash;
    private String inviteCode;
    private String status;
    private int openingSeconds;
    private int debateSeconds;
    private int closingSeconds;
}
