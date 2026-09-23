package com.nowakowskikonrad.cardgame.domain.engine;

import com.nowakowskikonrad.cardgame.domain.model.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class GameEngineTest {
    private final GameEngine engine = new GameEngine();

    @Test
    void shouldStartNewGameWithCorrectInitialState() {
        // GIVEN
        GameRules rules = GameRules.standard();

        Player p1 = createDummyPlayer("P1", rules.minDeckSize());
        Player p2 = createDummyPlayer("P2", rules.minDeckSize());

        // WHEN
        GameState state = engine.startNewGame(p1, p2, rules);

        // THEN
        assertNotNull(state.gameId());
        assertNotNull(state.gameRules());
        assertEquals(GameStatus.IN_PROGRESS, state.status());
        assertEquals(Turn.PLAYER_ONE, state.turn());
        assertEquals(1, state.turnNumber());

        PlayerState state1 = state.playerOne();
        assertEquals(rules.startingHp(), state1.hp());
        assertEquals(rules.startingMana(), state1.mana());
        assertEquals(rules.startingHandSize(), state1.hand().size(), "Wrong amount of cards in hand for player 1!");
        assertEquals(rules.minDeckSize() - rules.startingHandSize(), state1.drawPile().size(), "Wrong size of draw pile for player 1!");

        PlayerState state2 = state.playerTwo();
        assertEquals(rules.startingHp(), state2.hp());
        assertEquals(rules.startingMana(), state2.mana());
        assertEquals(rules.startingHandSize(), state2.hand().size(), "Wrong amount of cards in hand for player 2!");
        assertEquals(rules.minDeckSize() - rules.startingHandSize(), state2.drawPile().size(), "Wrong size of draw pile for player 2!");
    }

    private Player createDummyPlayer(String name, int deckSize) {
        List<CardInstance> dummyDeck = new ArrayList<>(deckSize);

        for (int i = 0; i < deckSize; i++) {
            Card dummyCard = new Card(UUID.randomUUID(), Integer.toString(i), i + 1, i + 2, "Card nr" + i);
            dummyDeck.add(new CardInstance(dummyCard.id(), 0, 0));
        }

        return new Player(UUID.randomUUID(), name, dummyDeck);
    }
}
