package com.nowakowskikonrad.cardgame.cardinstance;

import com.nowakowskikonrad.cardgame.cardinstance.dtos.AddCardRequest;
import com.nowakowskikonrad.cardgame.cardinstance.dtos.CardInstanceResponse;
import com.nowakowskikonrad.cardgame.user.UserPrincipal;
import io.vavr.NotImplementedError;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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
    public List<CardInstanceResponse> getCards(@AuthenticationPrincipal UserPrincipal principal) {
        return cardInstanceService.getPlayerCards(principal.getPlayerId());
    }

    @PostMapping("/me/cards")
    public ResponseEntity<?> addCardToDeck(@AuthenticationPrincipal UserPrincipal userPrincipal, @RequestBody AddCardRequest request) {
        throw new NotImplementedError();
    }

    @DeleteMapping("/me/cards/{instanceId}")
    public ResponseEntity<?> removeCardFromDeck(@AuthenticationPrincipal UserPrincipal userPrincipal, @PathVariable UUID instanceId) {
        throw new NotImplementedError();
    }
}
