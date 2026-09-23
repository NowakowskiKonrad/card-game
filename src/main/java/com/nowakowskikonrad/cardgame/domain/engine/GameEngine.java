package com.nowakowskikonrad.cardgame.domain.engine;

import com.nowakowskikonrad.cardgame.domain.model.*;

import java.util.*;

public class GameEngine {
    public GameEngine() {}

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


        PlayerState ps2 = new PlayerState(
                p2.id(),
                gameRules.startingHp(),
                gameRules.startingMana(),
                p2DrawPile,
                p2Hand,
                new ArrayList<>(gameRules.maxDeckSize())
        );

        this.drawCards(ps1, gameRules.startingHandSize(), gameRules.maxInHand());
        this.drawCards(ps2, gameRules.startingHandSize(), gameRules.maxInHand());

        return new GameState(
                UUID.randomUUID(),
                GameStatus.IN_PROGRESS,
                null,
                ps1,
                ps2,
                Turn.PLAYER_ONE,
                1,
                gameRules,
                seed
        );
    }

    private void drawCards(PlayerState playerState, int amount, int maxInHand) {
        while (amount > 0) {
            if (playerState.drawPile().isEmpty()) {
                if (playerState.discardPile().isEmpty())
                    return;

                playerState.drawPile().addAll(playerState.discardPile());
                Collections.shuffle(playerState.drawPile());
                playerState.discardPile().clear();
            }

            CardInstance drawCard = playerState.drawPile().removeLast();
            if (playerState.hand().size() < maxInHand) {
                playerState.hand().add(drawCard);
            } else {
                playerState.discardPile().add(drawCard);
            }

            amount -=1 ;
        }
    }
}
