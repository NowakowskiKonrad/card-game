package com.nowakowskikonrad.cardgame.cardinstance;

import com.nowakowskikonrad.cardgame.cardinstance.dtos.CardInstanceResponse;
import com.nowakowskikonrad.cardgame.common.exception.CardInstanceNotFoundException;
import com.nowakowskikonrad.cardgame.common.exception.PlayerNotFoundException;
import com.nowakowskikonrad.cardgame.player.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CardInstanceService {
    private final CardInstanceRepository cardInstanceRepository;
    private final PlayerRepository playerRepository;

    public List<CardInstanceResponse> getPlayerCards(UUID playerId) {
        List<CardInstanceEntity> cards = cardInstanceRepository.findByPlayerPublicId(playerId);
        if (cards.isEmpty() && !playerRepository.existsByPublicId(playerId)) {
            throw new PlayerNotFoundException(playerId);
        }

        return cards.stream().map(CardInstanceResponse::fromCardInstance).toList();
    }

    public CardInstanceResponse getCardInstance(UUID publicId) {
        return cardInstanceRepository.findByPublicId(publicId)
                .map(CardInstanceResponse::fromCardInstance)
                .orElseThrow(() -> new CardInstanceNotFoundException(publicId));
    }
}
