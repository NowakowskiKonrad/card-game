package com.nowakowskikonrad.cardgame.domain.model.commands;

// TODO: Add UUID of player that's requesting the command
import java.util.UUID;

public record EndTurnCommand() implements GameCommand {}
