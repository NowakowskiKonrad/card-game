package com.nowakowskikonrad.cardgame.cardinstance;

import com.nowakowskikonrad.cardgame.cardinstance.dtos.AddCardRequest;
import com.nowakowskikonrad.cardgame.cardinstance.dtos.CardInstanceResponse;
import com.nowakowskikonrad.cardgame.user.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<List<CardInstanceResponse>> addCardToDeck(@AuthenticationPrincipal UserPrincipal userPrincipal, @Valid @RequestBody AddCardRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardInstanceService.addCardInstance(userPrincipal.getPlayerId(), request));
    }

    @DeleteMapping("/me/cards/{instanceId}")
    public ResponseEntity<?> removeCardFromDeck(@AuthenticationPrincipal UserPrincipal userPrincipal, @PathVariable UUID instanceId) {
        cardInstanceService.removeCardInstance(userPrincipal.getPlayerId(), instanceId);
        return ResponseEntity.noContent().build();
    }
}
