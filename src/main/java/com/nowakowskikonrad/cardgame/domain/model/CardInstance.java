package com.nowakowskikonrad.cardgame.domain.model;

import java.util.UUID;

// Mutable instances of immutable cards
// In case there's more than one card of the same type in the deck this is used.
// Cards might get modified, so this structure is used for that exact purpose.
public record CardInstance(
        UUID card,
        String name,
        int baseDamage,
        int baseMana,
        int damageModifier,
        int manaModifier
) {
    public CardInstance {
        if (card == null) {
            throw new IllegalArgumentException("Card cannot be null");
        }
    }
}
