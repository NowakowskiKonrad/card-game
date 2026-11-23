package com.nowakowskikonrad.cardgame.game.dtos;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record StartMatchRequest(
        @NotNull UUID player1,
        @NotNull UUID player2
) {}
