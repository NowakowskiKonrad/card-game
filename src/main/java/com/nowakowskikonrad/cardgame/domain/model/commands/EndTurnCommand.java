package com.nowakowskikonrad.cardgame.domain.model.commands;


import java.util.UUID;

public record EndTurnCommand(UUID playerId) implements GameCommand {}
