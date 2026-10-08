package com.nowakowskikonrad.cardgame.domain.model.commands;

public sealed interface GameCommand permits PlayCardCommand, EndTurnCommand {
    //TODO: UUID playerId();
}

