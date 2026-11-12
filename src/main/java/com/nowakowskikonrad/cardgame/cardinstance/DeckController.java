package com.nowakowskikonrad.cardgame.cardinstance;

import com.nowakowskikonrad.cardgame.cardinstance.dto.CardInstanceResponse;
import com.nowakowskikonrad.cardgame.user.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/deck")
@RequiredArgsConstructor
public class DeckController {
    private final CardInstanceService cardInstanceService;

    @GetMapping("/{id}")
    public List<CardInstanceResponse> getPlayerCards(@PathVariable UUID id) {
        return cardInstanceService.getPlayerCards(id);
    }

    @GetMapping("/me")
    public List<CardInstanceResponse> getMyCards(@AuthenticationPrincipal UserPrincipal principal) {
        return cardInstanceService.getPlayerCards(principal.getPlayerId());
    }
}
