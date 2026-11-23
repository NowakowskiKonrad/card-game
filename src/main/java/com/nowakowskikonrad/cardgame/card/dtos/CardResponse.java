package com.nowakowskikonrad.cardgame.card.dtos;

import com.nowakowskikonrad.cardgame.card.CardEntity;

public record CardResponse (
    Long id,
    String name,
    int manaCost,
    int damage,
    String description
) {
    public CardResponse(CardEntity cardEntity) {
        this(cardEntity.getId(), cardEntity.getName(), cardEntity.getManaCost(), cardEntity.getDamage(), cardEntity.getDescription());
    }
}
