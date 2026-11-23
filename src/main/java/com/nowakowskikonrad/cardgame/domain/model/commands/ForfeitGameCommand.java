package com.nowakowskikonrad.cardgame.domain.model.commands;

import java.util.UUID;

public record ForfeitGameCommand(UUID playerId) implements GameCommand {
}
