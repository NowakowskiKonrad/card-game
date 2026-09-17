package com.nowakowskikonrad.cardgame.card;

import com.nowakowskikonrad.cardgame.card.dto.CardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CardService {
    private final CardRepository cardRepository;

    @Transactional(readOnly = true)
    public List<CardResponse> getAllCards() {
        return cardRepository.findAll()
                .stream()
                .map(CardResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public CardResponse getCardById(Long id) {
        CardEntity cardEntity = cardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Card with id: " + id + " not found."));
        return new CardResponse(cardEntity);
    }


}
