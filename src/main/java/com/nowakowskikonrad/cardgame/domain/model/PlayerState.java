package com.nowakowskikonrad.cardgame.domain.model;

import java.util.*;

public record PlayerState(
        UUID playerId,
        int hp,
        int mana,
        List<CardInstance> drawPile,
        List<CardInstance> hand,
        List<CardInstance> discardPile
) {
    public PlayerState {
        drawPile = List.copyOf(drawPile);
        hand = List.copyOf(hand);
        discardPile = List.copyOf(discardPile);
    }

    public PlayerState withStats(int hp, int mana) {
        return new PlayerState(
                this.playerId,
                hp,
                mana,
                this.drawPile,
                this.hand,
                this.discardPile
        );
    }

    public PlayerState spendMana(int mana) {
        return this.withStats(this.hp, this.mana - mana);
    }

    public PlayerState dealDamage(int damage) {
        return this.withStats(this.hp - damage, this.mana);
    }

    public PlayerState discardCard(CardInstance cardInstance) {
        if (!this.hand.contains(cardInstance))
            throw new IllegalArgumentException("Card not in hand!");

        List<CardInstance> newHand = new ArrayList<>(this.hand);
        newHand.remove(cardInstance);

        List<CardInstance> newDiscardPile = new ArrayList<>(this.discardPile);
        newDiscardPile.add(cardInstance);

        return new PlayerState(
                this.playerId,
                this.hp,
                this.mana,
                this.drawPile,
                newHand,
                newDiscardPile
        );
    }

    public PlayerState drawCards(int amount, int maxInHand, Random rng) {
        List<CardInstance> newDrawPile = new ArrayList<>(this.drawPile);
        List<CardInstance> newHand = new ArrayList<>(this.hand);
        List<CardInstance> newDiscardPile = new ArrayList<>(this.discardPile);

        while (amount > 0) {
            if (newDrawPile.isEmpty()) {
                if (newDiscardPile.isEmpty())
                    return this.withPiles(newDrawPile, newHand, newDiscardPile); // If both are empty all the players cards are in their hand.

                newDrawPile = new ArrayList<>(newDiscardPile);
                newDiscardPile.clear();
                Collections.shuffle(newDrawPile, rng);
            }

            CardInstance drawnCard = newDrawPile.removeLast();
            if (newHand.size() < maxInHand) {
                newHand.add(drawnCard);
            } else {
                newDiscardPile.add(drawnCard);
            }

            amount -=1 ;
        }

        return this.withPiles(newDrawPile, newHand, newDiscardPile);
    }

    private PlayerState withPiles(List<CardInstance> drawPile, List<CardInstance> hand, List<CardInstance> discardPile) {
        return new PlayerState(
                this.playerId,
                this.hp,
                this.mana,
                drawPile,
                hand,
                discardPile
        );
    }
}
