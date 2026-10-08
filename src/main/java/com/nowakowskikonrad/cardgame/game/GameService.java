package com.nowakowskikonrad.cardgame.game;

import com.nowakowskikonrad.cardgame.cardinstance.CardInstanceEntity;
import com.nowakowskikonrad.cardgame.cardinstance.CardInstanceRepository;
import com.nowakowskikonrad.cardgame.common.exception.PlayerNotFoundException;
import com.nowakowskikonrad.cardgame.domain.engine.GameEngine;
import com.nowakowskikonrad.cardgame.domain.model.*;
import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import com.nowakowskikonrad.cardgame.gamelog.GameLogEntity;
import com.nowakowskikonrad.cardgame.gamelog.GameLogRepository;
import com.nowakowskikonrad.cardgame.gamematch.GameMatchEntity;
import com.nowakowskikonrad.cardgame.gamematch.GameMatchRepository;
import com.nowakowskikonrad.cardgame.player.PlayerEntity;
import com.nowakowskikonrad.cardgame.player.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GameService {
    private final GameEngine gameEngine = new GameEngine();
    private final PlayerRepository playerRepository;
    private final CardInstanceRepository cardInstanceRepository;
    private final GameMatchRepository gameMatchRepository;
    private final GameLogRepository gameLogRepository;

    @Transactional
    public UUID startMatch(UUID player1, UUID player2) {
        PlayerEntity playerOneEntity = getPlayerEntity(player1);
        PlayerEntity playerTwoEntity = getPlayerEntity(player2);
        Player newPlayerOne = getDomainPlayer(playerOneEntity);
        Player newPlayerTwo = getDomainPlayer(playerTwoEntity);
        GameState newGame = gameEngine.startNewGame(newPlayerOne, newPlayerTwo, GameRules.standard());

        GameMatchEntity newMatch = new GameMatchEntity(
                null,
                UUID.randomUUID(),
                playerOneEntity,
                playerTwoEntity,
                GameStatus.IN_PROGRESS,
                null,
                newGame,
                Instant.now(),
                Instant.now());

        gameMatchRepository.save(newMatch);

        return newMatch.getPublicId();
    }

    @Transactional
    public UUID makeMove(UUID gameId, GameCommand command) {
        GameMatchEntity currentMatchEntity = gameMatchRepository.findByPublicId(gameId);
        GameState currentState = currentMatchEntity.getGameStateJson();

        GameState nextState = gameEngine.makeMove(currentState, command);
        GameMatchEntity nextMatchEntity = currentMatchEntity.fromDomainState(nextState);

        gameMatchRepository.save(nextMatchEntity);
        PlayerEntity activePlayer = playerRepository.getByPublicId(currentState.activePlayerId());
        // TODO: After updating domain code request the UUID of player from command
        GameLogEntity gameLog = new GameLogEntity(
                null,
                0L,
                nextMatchEntity,
                activePlayer,
                command,
                Instant.now()
        );
        gameLogRepository.save(gameLog);

        return nextMatchEntity.getPublicId();
    }

    private PlayerEntity getPlayerEntity(UUID playerId) {
        return playerRepository.findByPublicId(playerId)
                .orElseThrow(() -> new PlayerNotFoundException(playerId));
    }

    private Player getDomainPlayer(PlayerEntity player) {
        List<CardInstance> playerDeck = cardInstanceRepository.findByPlayerPublicId(player.getPublicId())
                .stream()
                .map(this::toDomainCardInstance)
                .toList();
        return new Player(player.getPublicId(), player.getName(), List.copyOf(playerDeck));
    }

    private CardInstance toDomainCardInstance(CardInstanceEntity cardInstanceEntity) {
        return new CardInstance(
                cardInstanceEntity.getPublicId(),
                cardInstanceEntity.getName(),
                cardInstanceEntity.getBaseDamage(),
                cardInstanceEntity.getBaseMana(),
                cardInstanceEntity.getDamageModifier(),
                cardInstanceEntity.getManaModifier()
        );
    }
}







