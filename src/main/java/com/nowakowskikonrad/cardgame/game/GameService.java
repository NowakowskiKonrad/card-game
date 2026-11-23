package com.nowakowskikonrad.cardgame.game;

import com.nowakowskikonrad.cardgame.cardinstance.CardInstanceEntity;
import com.nowakowskikonrad.cardgame.cardinstance.CardInstanceRepository;
import com.nowakowskikonrad.cardgame.common.exception.GameNotFoundException;
import com.nowakowskikonrad.cardgame.common.exception.PlayerNotFoundException;
import com.nowakowskikonrad.cardgame.domain.engine.GameEngine;
import com.nowakowskikonrad.cardgame.domain.model.*;
import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import com.nowakowskikonrad.cardgame.game.dtos.MatchSummaryResponse;
import com.nowakowskikonrad.cardgame.game.dtos.MatchViewResponse;
import com.nowakowskikonrad.cardgame.game.dtos.StartMatchRequest;
import com.nowakowskikonrad.cardgame.gamelog.GameLogEntity;
import com.nowakowskikonrad.cardgame.gamelog.GameLogRepository;
import com.nowakowskikonrad.cardgame.gamematch.GameMatchEntity;
import com.nowakowskikonrad.cardgame.gamematch.GameMatchRepository;
import com.nowakowskikonrad.cardgame.player.PlayerEntity;
import com.nowakowskikonrad.cardgame.player.PlayerRepository;
import io.vavr.control.Either;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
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
    public Either<GameError, MatchViewResponse> startMatch(UUID theOneWhoStarts, StartMatchRequest request) {
        PlayerEntity playerOneEntity = getPlayerEntity(request.player1());
        PlayerEntity playerTwoEntity = getPlayerEntity(request.player2());
        Player newPlayerOne = getDomainPlayer(playerOneEntity);
        Player newPlayerTwo = getDomainPlayer(playerTwoEntity);
        Either<GameError, GameState> newGameEither = gameEngine.startNewGame(
                newPlayerOne,
                newPlayerTwo,
                GameRules.standard()
        );

        if (newGameEither.isLeft()) {
            return Either.left(newGameEither.getLeft());
        }

        GameMatchEntity newMatch = new GameMatchEntity(
                null,
                UUID.randomUUID(),
                playerOneEntity,
                playerTwoEntity,
                GameStatus.IN_PROGRESS,
                null,
                newGameEither.get(),
                Instant.now(),
                Instant.now());

        gameMatchRepository.save(newMatch);

        return Either.right(MatchViewResponse.from(newMatch, theOneWhoStarts));
    }

    @Transactional
    public Either<GameError, MatchViewResponse> makeMove(UUID gameId, GameCommand command) {
        GameMatchEntity currentMatchEntity = gameMatchRepository.findByPublicId(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));
        GameState currentState = currentMatchEntity.getGameStateJson();

        Either<GameError, GameState> eitherState = gameEngine.makeMove(currentState, command);
        if (eitherState.isLeft()) {
            return Either.left(eitherState.getLeft());
        }
        GameState nextState = eitherState.get();
        GameMatchEntity nextMatchEntity = currentMatchEntity.fromDomainState(nextState);

        gameMatchRepository.save(nextMatchEntity);
        PlayerEntity activePlayer = playerRepository.getByPublicId(command.playerId());

        Long nextSequenceNumber = gameLogRepository.findFirstByGameMatchOrderBySequenceNumberDesc(currentMatchEntity)
                .map(l -> l.getSequenceNumber() + 1L)
                .orElse(1L);

        GameLogEntity gameLog = new GameLogEntity(
                null,
                nextSequenceNumber,
                nextMatchEntity,
                activePlayer,
                command,
                Instant.now()
        );
        gameLogRepository.save(gameLog);

        return Either.right(MatchViewResponse.from(nextMatchEntity, command.playerId()));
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

    @Transactional(readOnly = true)
    public Optional<MatchViewResponse> getMatch(UUID playerId, UUID matchId) {
        return gameMatchRepository.findByPublicId(matchId)
                .filter(match -> match.getPlayer1().getPublicId().equals(playerId)
                        || match.getPlayer2().getPublicId().equals(playerId))
                .map(match -> MatchViewResponse.from(match, playerId));
    }

    @Transactional(readOnly = true)
    public List<MatchSummaryResponse> getActiveMatches() {
        return gameMatchRepository.findByStatusOrderByCreatedAtDesc(GameStatus.IN_PROGRESS)
                .stream()
                .map(MatchSummaryResponse::from)
                .toList();
    }
}







