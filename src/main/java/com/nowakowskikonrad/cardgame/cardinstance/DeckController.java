package com.nowakowskikonrad.cardgame.cardinstance;

import com.nowakowskikonrad.cardgame.cardinstance.dto.CardInstanceResponse;
import lombok.RequiredArgsConstructor;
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
}
