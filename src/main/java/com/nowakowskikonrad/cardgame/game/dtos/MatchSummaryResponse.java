package com.nowakowskikonrad.cardgame.game.dtos;

import com.nowakowskikonrad.cardgame.gamematch.GameMatchEntity;
import com.nowakowskikonrad.cardgame.player.dtos.PlayerResponse;

import java.time.Instant;
import java.util.UUID;

public record MatchSummaryResponse(
        UUID matchId,
        PlayerResponse player1,
        PlayerResponse player2,
        Instant createdAt
) {
    public static MatchSummaryResponse from(GameMatchEntity matchEntity) {
        return new MatchSummaryResponse(
                matchEntity.getPublicId(),
                PlayerResponse.fromPlayerEntity(matchEntity.getPlayer1()),
                PlayerResponse.fromPlayerEntity(matchEntity.getPlayer2()),
                matchEntity.getCreatedAt()
        );
    }
}