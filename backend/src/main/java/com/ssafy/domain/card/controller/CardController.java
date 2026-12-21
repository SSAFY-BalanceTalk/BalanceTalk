package com.ssafy.domain.card.controller;

import com.ssafy.domain.card.dto.CardResponse;
import com.ssafy.domain.card.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @GetMapping("/me")
    public List<CardResponse> getMyCards(@AuthenticationPrincipal Long userId) {
        return cardService.getMyCards(userId);
    }
}
