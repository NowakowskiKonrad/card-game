package com.nowakowskikonrad.cardgame.domain.model;

public record GameRules(
        int startingHp,
        int startingMana,
        int maxDeckSize,
        int minDeckSize,
        int startingHandSize,
        int maxInHand
) {
    public static GameRules standard() {
        return new GameRules(
                30,
                3,
                30,
                5,
                3,
                10
        );
    }
}