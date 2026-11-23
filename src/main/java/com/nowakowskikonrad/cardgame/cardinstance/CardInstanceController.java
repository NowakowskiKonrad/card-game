package com.nowakowskikonrad.cardgame.cardinstance;

import com.nowakowskikonrad.cardgame.cardinstance.dtos.CardInstanceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/card-instances")
@RequiredArgsConstructor
public class CardInstanceController {
    private final CardInstanceService cardInstanceService;

    @GetMapping("/{id}")
    public CardInstanceResponse getCardInstance(@PathVariable UUID id) {
        return cardInstanceService.getCardInstance(id);
    }
}
