package com.nowakowskikonrad.cardgame.domain.model;

import java.util.UUID;

public record GameState(
        UUID gameId,
        GameStatus status,
        UUID winner,
        PlayerState playerOne,
        PlayerState playerTwo,
        UUID activePlayerId,
        int turnNumber,
        GameRules gameRules,
        long initialSeed
) {
    public PlayerState getPlayer(UUID playerId) {
        if (playerOne.playerId().equals(playerId)) return playerOne;
        if (playerTwo.playerId().equals(playerId)) return playerTwo;
        throw new IllegalArgumentException("Player not found: " + playerId);
    }

    public PlayerState getOpponent(UUID playerId) {
        if (playerOne.playerId().equals(playerId)) return playerTwo;
        if (playerTwo.playerId().equals(playerId)) return playerOne;
        throw new IllegalArgumentException("Player not found: " + playerId);
    }

    public GameState withPlayer(PlayerState updated) {
        if (this.playerOne.playerId().equals(updated.playerId())) {
            return new GameState(gameId, status, winner, updated, playerTwo, activePlayerId, turnNumber, gameRules, initialSeed);
        }
        if (this.playerTwo.playerId().equals(updated.playerId())) {
            return new GameState(gameId, status, winner, playerOne, updated, activePlayerId, turnNumber, gameRules, initialSeed);
        }
        throw new IllegalArgumentException("Player not Found: " + updated.playerId());
    }

    public GameState withPlayers(PlayerState playerOne, PlayerState playerTwo) {
        return this.withPlayer(playerOne).withPlayer(playerTwo);
    }

    public GameState finishGame(PlayerState winner) {
        return new GameState(gameId, GameStatus.FINISHED, winner.playerId(), playerOne, playerTwo, activePlayerId, turnNumber, gameRules, initialSeed);
    }

    public GameState advanceTurn() {
        UUID nextPlayer;
        if (this.activePlayerId.equals(this.playerOne.playerId())) {
            nextPlayer = this.playerTwo.playerId();
        } else {
            nextPlayer = this.playerOne.playerId();
        }
        return new GameState(gameId, status, winner, playerOne, playerTwo, nextPlayer, turnNumber + 1, gameRules, initialSeed);
    }

    public PlayerState getActivePlayer() {
        if (this.activePlayerId.equals(this.playerOne.playerId())) {
            return this.playerOne();
        } else {
            return this.playerTwo();
        }
    }
}
