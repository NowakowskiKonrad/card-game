package com.nowakowskikonrad.cardgame.domain.engine;

import com.nowakowskikonrad.cardgame.domain.model.*;
import com.nowakowskikonrad.cardgame.domain.model.commands.EndTurnCommand;
import com.nowakowskikonrad.cardgame.domain.model.commands.ForfeitGameCommand;
import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import com.nowakowskikonrad.cardgame.domain.model.commands.PlayCardCommand;
import io.vavr.control.Either;

import java.util.*;

public class GameEngine {
    public Either<GameError, GameState> startNewGame (Player p1, Player p2, GameRules gameRules) {
        if (p1.equals(p2))
            return Either.left(new GameError.SamePlayerMatch());

        if (gameRules == null) gameRules = GameRules.standard();

        if (p1.deck().size() < gameRules.minDeckSize() || p2.deck().size() < gameRules.minDeckSize()) {
            return Either.left(new GameError.DeckTooSmall());
        }

        long seed = new Random().nextLong();
        Random rng = new Random(seed);

        List<CardInstance> p1DrawPile = new ArrayList<>(p1.deck());
        List<CardInstance> p2DrawPile = new ArrayList<>(p2.deck());

        Collections.shuffle(p1DrawPile, rng);
        Collections.shuffle(p2DrawPile, rng);

        List<CardInstance> p1Hand = new ArrayList<>(gameRules.startingHandSize());
        List<CardInstance> p2Hand = new ArrayList<>(gameRules.startingHandSize());

        PlayerState ps1 = new PlayerState(
                p1.id(),
                gameRules.startingHp(),
                gameRules.startingMana(),
                p1DrawPile,
                p1Hand,
                new ArrayList<>(gameRules.maxDeckSize())
        );
        ps1 = ps1.drawCards(gameRules.startingHandSize(), gameRules.maxInHand(), rng);

        PlayerState ps2 = new PlayerState(
                p2.id(),
                gameRules.startingHp(),
                gameRules.startingMana(),
                p2DrawPile,
                p2Hand,
                new ArrayList<>(gameRules.maxDeckSize())
        );
        ps2 = ps2.drawCards(gameRules.startingHandSize(), gameRules.maxInHand(), rng);

        return Either.right(new GameState(
                UUID.randomUUID(),
                GameStatus.IN_PROGRESS,
                null,
                ps1,
                ps2,
                ps1.playerId(),
                1,
                gameRules,
                seed
        ));
    }

    public Either<GameError, GameState> makeMove(GameState gameState, GameCommand gameCommand) {
        if (gameState.status().equals(GameStatus.FINISHED))
            return Either.left(new GameError.GameEnded());

        return switch (gameCommand) {
            case PlayCardCommand cmd -> handlePlayCard(gameState, cmd);
            case EndTurnCommand cmd -> handleEndTurn(gameState, cmd);
            case ForfeitGameCommand cmd -> handleForfeitGame(gameState, cmd);
        };
    }

    private Either<GameError, GameState> handlePlayCard(GameState gameState, PlayCardCommand cmd) {
        if (!gameState.activePlayerId().equals(cmd.playerId())) {
            return Either.left(new GameError.NotPlayerTurn());
        }

        Either<GameError, PlayerState> caster_either = gameState.getPlayer(cmd.playerId());
        Either<GameError, PlayerState> target_either = gameState.getPlayer(cmd.targetId());

        if (caster_either.isLeft())
            return Either.left(caster_either.getLeft());
        if (target_either.isLeft())
            return Either.left(target_either.getLeft());

        PlayerState caster = caster_either.get();
        PlayerState target = target_either.get();

        Optional<CardInstance> playedCardOpt = caster.hand().stream()
                .filter(c -> c.card().equals(cmd.cardId()))
                .findFirst();

        if (playedCardOpt.isEmpty()) {
            return Either.left(new GameError.CardNotFoundInHand());
        }

        CardInstance playedCard = playedCardOpt.get();

        int finalCost = Math.max(0, playedCard.baseMana() + playedCard.manaModifier());
        if (caster.mana() < finalCost) {
            return Either.left(new GameError.NotEnoughMana());
        }

        int finalDamage = playedCard.baseDamage() + playedCard.damageModifier();
        caster = caster.spendMana(finalCost).discardCard(playedCard);

        boolean selfCast = target.playerId().equals(caster.playerId());

        if (selfCast) {
            caster = caster.dealDamage(finalDamage);
            target = caster;
            gameState = gameState.withPlayer(caster);
        } else {
            target = target.dealDamage(finalDamage);
            gameState = gameState.withPlayers(caster, target);
        }

        if (target.hp() <= 0) {
            PlayerState winner = selfCast ? gameState.getOpponent(caster.playerId()).get() : caster;
            return Either.right(gameState.finishGame(winner));
        }

        if (caster.mana() == 0)
            return handleEndTurn(gameState, cmd);

        return Either.right(gameState);
    }

    private Either<GameError, GameState> handleEndTurn(GameState gameState, GameCommand cmd) {
        if (!cmd.playerId().equals(gameState.activePlayerId()))
            return Either.left(new GameError.NotPlayerTurn());

        Random rng = new Random(gameState.initialSeed() + gameState.turnNumber());

        PlayerState activePlayer = gameState.getActivePlayer();
        PlayerState newPlayerState = activePlayer
                .drawCards(gameState.gameRules().startingHandSize(), gameState.gameRules().maxInHand(), rng)
                .withStats(activePlayer.hp(), gameState.gameRules().startingMana());

        GameState newGameState = gameState.withPlayer(newPlayerState).advanceTurn();

        return Either.right(newGameState);
    }

    private Either<GameError, GameState> handleForfeitGame(GameState gameState, ForfeitGameCommand cmd) {
        Either<GameError, PlayerState> opponent = gameState.getOpponent(cmd.playerId());
        if (opponent.isLeft())
            return Either.left(opponent.getLeft());
        return Either.right(gameState.finishGame(opponent.get()));
    }
}
