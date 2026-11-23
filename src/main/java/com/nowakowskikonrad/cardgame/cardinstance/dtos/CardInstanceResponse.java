package com.nowakowskikonrad.cardgame.cardinstance.dtos;

import com.nowakowskikonrad.cardgame.cardinstance.CardInstanceEntity;
import com.nowakowskikonrad.cardgame.domain.model.CardInstance;

import java.util.UUID;

public record CardInstanceResponse(UUID publicId, String name, int damage, int mana) {
    public static CardInstanceResponse fromCardInstance(CardInstanceEntity cardInstanceEntity) {
        return new CardInstanceResponse(
                cardInstanceEntity.getPublicId(),
                cardInstanceEntity.getName(),
                cardInstanceEntity.getBaseDamage() + cardInstanceEntity.getDamageModifier(),
                Math.max(0, cardInstanceEntity.getBaseMana() + cardInstanceEntity.getManaModifier())
        );
    }

    public static CardInstanceResponse fromDomain(CardInstance cardInstance) {
        return new CardInstanceResponse(
                cardInstance.card(),
                cardInstance.name(),
                cardInstance.baseDamage() + cardInstance.damageModifier(),
                Math.max(0, cardInstance.baseMana() + cardInstance.manaModifier())
        );
    }
}
