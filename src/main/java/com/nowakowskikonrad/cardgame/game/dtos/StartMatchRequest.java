package com.nowakowskikonrad.cardgame.game.dtos;

import java.util.UUID;

public record StartMatchRequest(UUID player1, UUID player2) {}
