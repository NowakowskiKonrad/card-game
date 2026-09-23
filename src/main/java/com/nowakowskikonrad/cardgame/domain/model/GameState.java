package com.nowakowskikonrad.cardgame.domain.model;

import java.util.UUID;

public record GameState(
        UUID gameId,
        GameStatus status,
        UUID winner,
        PlayerState playerOne,
        PlayerState playerTwo,
        Turn turn,
        int turnNumber,
        GameRules gameRules,
        long initialSeed
) {}
