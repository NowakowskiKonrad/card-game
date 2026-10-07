package com.nowakowskikonrad.cardgame.cardinstance.dto;

import com.nowakowskikonrad.cardgame.cardinstance.CardInstanceEntity;

import java.util.UUID;

public record CardInstanceResponse(UUID publicId, String name, int damage, int mana) {
    public static CardInstanceResponse fromCardInstance(CardInstanceEntity cardInstanceEntity) {
        return new CardInstanceResponse(cardInstanceEntity.getPublicId(), cardInstanceEntity.getName(), cardInstanceEntity.getBaseDamage() + cardInstanceEntity.getDamageModifier(), cardInstanceEntity.getBaseMana() + cardInstanceEntity.getManaModifier());
    }
}
