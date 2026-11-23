package com.nowakowskikonrad.cardgame.cardinstance;

import com.nowakowskikonrad.cardgame.card.CardEntity;
import com.nowakowskikonrad.cardgame.card.CardRepository;
import com.nowakowskikonrad.cardgame.cardinstance.dtos.AddCardRequest;
import com.nowakowskikonrad.cardgame.cardinstance.dtos.CardInstanceResponse;
import com.nowakowskikonrad.cardgame.common.exception.CardInstanceNotFoundException;
import com.nowakowskikonrad.cardgame.common.exception.CardNotFoundException;
import com.nowakowskikonrad.cardgame.common.exception.PlayerNotFoundException;
import com.nowakowskikonrad.cardgame.domain.model.GameRules;
import com.nowakowskikonrad.cardgame.player.PlayerEntity;
import com.nowakowskikonrad.cardgame.player.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CardInstanceService {
    private final CardInstanceRepository cardInstanceRepository;
    private final PlayerRepository playerRepository;
    private final CardRepository cardRepository;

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

    @Transactional
    public List<CardInstanceResponse> addCardInstance(UUID playerId, AddCardRequest request) {
        CardEntity card = cardRepository.findById(request.cardId()).orElseThrow(
                () -> new CardNotFoundException(request.cardId())
        );
        PlayerEntity player = playerRepository.findByPublicId(playerId).orElseThrow(
                () -> new PlayerNotFoundException(playerId)
        );

        long currentDeckSize = cardInstanceRepository.countByPlayerPublicId(playerId);
        int maxDeckSize = GameRules.standard().maxDeckSize();
        if (currentDeckSize + request.quantity() > maxDeckSize)
            throw new IllegalArgumentException("Deck cannot be bigger than " + maxDeckSize + " cards.");

        ArrayList<CardInstanceEntity> cardInstanceEntities = new ArrayList<>();
        for (int i = 0; i < request.quantity(); i++) {
            cardInstanceEntities.add(new CardInstanceEntity(null, UUID.randomUUID(), card, player, card.getName(), card.getDamage(), card.getManaCost(), 0, 0));
        }

        return cardInstanceRepository.saveAll(cardInstanceEntities)
                .stream()
                .map(CardInstanceResponse::fromCardInstance)
                .toList();
    }

    @Transactional
    public void removeCardInstance(UUID playerId, UUID instanceId) {
        CardInstanceEntity cardInstance = cardInstanceRepository
                .findByPublicIdAndPlayerPublicId(instanceId, playerId)
                .orElseThrow(() -> new CardInstanceNotFoundException(instanceId));

        cardInstanceRepository.delete(cardInstance);
    }
}
