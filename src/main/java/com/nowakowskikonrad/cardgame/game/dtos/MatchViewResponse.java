package com.nowakowskikonrad.cardgame.game.dtos;

import com.nowakowskikonrad.cardgame.cardinstance.dtos.CardInstanceResponse;
import com.nowakowskikonrad.cardgame.domain.model.GameRules;
import com.nowakowskikonrad.cardgame.domain.model.GameState;
import com.nowakowskikonrad.cardgame.domain.model.GameStatus;
import com.nowakowskikonrad.cardgame.domain.model.PlayerState;
import com.nowakowskikonrad.cardgame.gamematch.GameMatchEntity;
import com.nowakowskikonrad.cardgame.player.PlayerEntity;

import java.util.List;
import java.util.UUID;

public record MatchViewResponse(
        UUID matchId,
        GameStatus status,
        UUID winnerId,
        int turnNumber,
        UUID activePlayerId,
        boolean isMyTurn,
        PlayerView me,
        OpponentView opponent,
        GameRules rules
) {
    public record PlayerView(
            UUID playerId,
            String name,
            int hp,
            int mana,
            List<CardInstanceResponse> hand,
            int drawPileSize,
            List<CardInstanceResponse> discardPile
    ) {}

    public record OpponentView(
            UUID playerId,
            String name,
            int hp,
            int mana,
            int handSize,
            int drawPileSize,
            List<CardInstanceResponse> discardPile
    ) {}

    public static MatchViewResponse from(GameMatchEntity matchEntity, UUID requesterId) {
        boolean isPlayerOne = matchEntity.getPlayer1().getPublicId().equals(requesterId);
        boolean isPlayerTwo = matchEntity.getPlayer2().getPublicId().equals(requesterId);

        if (!isPlayerOne && !isPlayerTwo) {
            throw new IllegalArgumentException("Player " + requesterId + " is not a participant of match " + matchEntity.getPublicId());
        }

        PlayerEntity meEntity = isPlayerOne ? matchEntity.getPlayer1() : matchEntity.getPlayer2();
        PlayerEntity opponentEntity = isPlayerOne ? matchEntity.getPlayer2() : matchEntity.getPlayer1();

        GameState state = matchEntity.getGameStateJson();
        PlayerState meState = state.getPlayer(meEntity.getPublicId()).get();
        PlayerState opponentState = state.getPlayer(opponentEntity.getPublicId()).get();

        PlayerView meView = new PlayerView(
                meEntity.getPublicId(),
                meEntity.getName(),
                meState.hp(),
                meState.mana(),
                meState.hand().stream().map(CardInstanceResponse::fromDomain).toList(),
                meState.drawPile().size(),
                meState.discardPile().stream().map(CardInstanceResponse::fromDomain).toList()
        );

        OpponentView opponentView = new OpponentView(
                opponentEntity.getPublicId(),
                opponentEntity.getName(),
                opponentState.hp(),
                opponentState.mana(),
                opponentState.hand().size(),
                opponentState.drawPile().size(),
                opponentState.discardPile().stream().map(CardInstanceResponse::fromDomain).toList()
        );

        return new MatchViewResponse(
                matchEntity.getPublicId(),
                state.status(),
                state.winner(),
                state.turnNumber(),
                state.activePlayerId(),
                state.activePlayerId().equals(requesterId),
                meView,
                opponentView,
                state.gameRules()
        );
    }
}