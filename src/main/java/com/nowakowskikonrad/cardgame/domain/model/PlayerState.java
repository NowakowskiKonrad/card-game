package com.nowakowskikonrad.cardgame.domain.model;

import java.util.List;
import java.util.UUID;

public record PlayerState(
        UUID playerId,
        int hp,
        int mana,
        List<CardInstance> drawPile,
        List<CardInstance> hand,
        List<CardInstance> discardPile
) {}
