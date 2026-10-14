package com.nowakowskikonrad.cardgame.domain.model.commands;

import java.util.UUID;

public record PlayCardCommand(UUID playerId, UUID targetId, UUID cardId) implements GameCommand {}
