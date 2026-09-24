package com.nowakowskikonrad.cardgame.domain.engine;

import com.nowakowskikonrad.cardgame.domain.model.*;
import com.nowakowskikonrad.cardgame.domain.model.commands.EndTurnCommand;
import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import com.nowakowskikonrad.cardgame.domain.model.commands.PlayCardCommand;

import java.util.*;

public class GameEngine {
    private List<Card> cardLibrary;
    public GameEngine(List<Card> cardLibrary) {
        this.cardLibrary = List.copyOf(cardLibrary);
    }

    public GameState startNewGame (Player p1, Player p2, GameRules gameRules) {
        if (gameRules == null) gameRules = GameRules.standard();

        if (p1.deck().size() < gameRules.minDeckSize() || p2.deck().size() < gameRules.minDeckSize()) {
            throw new IllegalArgumentException("Deck cannot be smaller than " + gameRules.minDeckSize() + " cards.");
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

        return new GameState(
                UUID.randomUUID(),
                GameStatus.IN_PROGRESS,
                null,
                ps1,
                ps2,
                ps1.playerId(),
                1,
                gameRules,
                seed
        );
    }

    public GameState makeMove(GameState gameState, GameCommand gameCommand) {
        return switch (gameCommand) {
            case PlayCardCommand cmd -> handlePlayCard(gameState, cmd);
            case EndTurnCommand cmd -> handleEndTurn(gameState);
        };
    }

    private GameState handlePlayCard(GameState gameState, PlayCardCommand cmd) {
        if (!gameState.activePlayerId().equals(cmd.casterId()))
            throw new IllegalArgumentException("It's not your turn!");

        PlayerState caster = gameState.getPlayer(cmd.casterId());
        PlayerState target = gameState.getPlayer(cmd.targetId());

        CardInstance playedCard = caster.hand().stream()
                .filter(c -> c.card().equals(cmd.cardId()))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);

        Card motherCard = cardLibrary.stream()
                .filter(c -> c.id().equals(playedCard.card()))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);

        int finalCost = Math.max(0, playedCard.manaModifier() + motherCard.manaCost());
        if (caster.mana() < finalCost) {
            throw new IllegalStateException("Caster has not enough mana.");
        }

        int finalDamage = playedCard.damageModifier() + motherCard.damage();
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
            PlayerState winner = selfCast ? gameState.getOpponent(caster.playerId()) : caster;
            return gameState.finishGame(winner);
        }

        if (caster.mana() == 0)
            return handleEndTurn(gameState);

        return gameState;
    }

    private GameState handleEndTurn(GameState gameState) {
        return null;
    }
}
