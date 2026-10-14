package com.nowakowskikonrad.cardgame.domain.model.commands;

import java.util.UUID;

public sealed interface GameCommand permits PlayCardCommand, EndTurnCommand {
    UUID playerId();
}

