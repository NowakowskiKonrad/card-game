package com.nowakowskikonrad.cardgame.domain.engine;

import com.nowakowskikonrad.cardgame.domain.model.*;
import com.nowakowskikonrad.cardgame.domain.model.commands.EndTurnCommand;
import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import com.nowakowskikonrad.cardgame.domain.model.commands.PlayCardCommand;
import io.vavr.control.Either;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class GameEngineTest {
    private final UUID P1_ID = UUID.randomUUID();
    private final UUID P2_ID = UUID.randomUUID();

    private final UUID FIREBALL_ID = UUID.randomUUID();
    private final UUID HEAL_ID = UUID.randomUUID();

    private final List<Card> cardLibrary = List.of(
            new Card(FIREBALL_ID, "FIREBALL", 2,  4),
            new Card(HEAL_ID, "HEAL", 1,  -3)
    );

    private final GameEngine engine = new GameEngine();

    private GameState game(UUID activePlayer, int p1Hp, int p1Mana, List<CardInstance> p1Hand, int p2Hp) {
        PlayerState p1 = new PlayerState(P1_ID, p1Hp, p1Mana, List.of(), p1Hand, List.of());
        PlayerState p2 = new PlayerState(P2_ID, p2Hp, 3, List.of(), List.of(), List.of());
        return new GameState(
                UUID.randomUUID(),
                GameStatus.IN_PROGRESS,
                null,
                p1,
                p2,
                activePlayer,
                1,
                GameRules.standard(),
                0L
        );
    }

    @Test
    void shouldStartNewGameWithCorrectInitialState() {
        // GIVEN
        GameRules rules = GameRules.standard();

        Player p1 = createDummyPlayer("P1", rules.minDeckSize());
        Player p2 = createDummyPlayer("P2", rules.minDeckSize());

        // WHEN
        GameState state = engine.startNewGame(p1, p2, rules).get();

        // THEN
        assertNotNull(state.gameId());
        assertNotNull(state.gameRules());
        assertEquals(GameStatus.IN_PROGRESS, state.status());
        assertEquals(p1.id(), state.activePlayerId());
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
            Card dummyCard = new Card(UUID.randomUUID(), Integer.toString(i), i + 1, i + 2);
            dummyDeck.add(new CardInstance(dummyCard.id(), "", 0, 0, 0, 0));
        }

        return new Player(UUID.randomUUID(), name, dummyDeck);
    }

    @ParameterizedTest(name = "Start HP: {0}, DmgMod: {1} -> Expected HP: {2}, Expected Mana: {3}")
    @CsvSource({
         // targetHp,    dmgMod, expectedHp,  expectedMana
            "20,         0,      16,          1",
            "20,         2,      14,          1",
            "20,        -2,      18,          1",
            "4,          0,       0,          1",
            "3,          0,      -1,          1"
    })
    void shouldExecutePlayCardForVariousInputs(int targetHp, int dmgMod, int expectedHp, int expectedMana) {
        // GIVEN
        CardInstance fireball = new CardInstance(
                FIREBALL_ID,
                "FIREBALL",
                4,
                3,
                dmgMod,
                0
        );
        GameState state = game(P1_ID, 30, 4, List.of(fireball), targetHp);
        PlayCardCommand cmd = new PlayCardCommand(P1_ID, P2_ID, FIREBALL_ID);

        // WHEN
        GameState result = engine.makeMove(state, cmd).get();

        // THEN
        PlayerState target = result.getPlayer(P2_ID).get();
        PlayerState caster = result.getPlayer(P1_ID).get();

        assertEquals(expectedHp, target.hp());
        assertEquals(expectedMana, caster.mana());
        assertTrue(caster.hand().isEmpty());
        assertEquals(1, caster.discardPile().size());
        assertTrue(caster.drawPile().isEmpty());
    }

    @Test
    void shouldFinishGameWhenTargetHpReachesZero() {
        // GIVEN
        CardInstance fireball = new CardInstance(
                FIREBALL_ID,
                "FIREBALL",
                999,
                0,
                0,
                0
        );
        GameState state = game(P1_ID, 30, 3, List.of(fireball), 4);
        GameCommand cmd = new PlayCardCommand(P1_ID, P2_ID, fireball.card());

        // WHEN
        GameState result = engine.makeMove(state, cmd).get();

        // THEN
        assertEquals(GameStatus.FINISHED, result.status());
        assertEquals(P1_ID, result.winner());
    }

    @Test
    void shouldAwardWinToOpponentOnSuicide() {
        // GIVEN
        CardInstance fireball = new CardInstance(
                FIREBALL_ID,
                "FIREBALL",
                999,
                0,
                0,
                0
        );
        GameState state = game(P1_ID, 30, 3, List.of(fireball), 4);
        GameCommand cmd = new PlayCardCommand(P1_ID, P1_ID, fireball.card());

        // WHEN
        GameState result = engine.makeMove(state, cmd).get();

        // THEN
        assertEquals(GameStatus.FINISHED, result.status());
        assertEquals(P2_ID, result.winner());
    }

    @Test
    void shouldModifyHpAndManaOnSelfHeal() {
        // GIVEN
        CardInstance heal = new CardInstance(HEAL_ID, "HEAL", -3, 1, 0, 0);
        GameState state = game(P1_ID, 10, 3, List.of(heal), 4);
        GameCommand cmd = new PlayCardCommand(P1_ID, P1_ID, heal.card());

        // WHEN
        GameState result = engine.makeMove(state, cmd).get();

        // THEN
        PlayerState caster = result.getPlayer(P1_ID).get();
        assertEquals(13, caster.hp());
        assertEquals(2, caster.mana());
        assertTrue(caster.hand().isEmpty());

        PlayerState opponent = result.getPlayer(P2_ID).get();
        assertEquals(4, opponent.hp());
        assertEquals(3, opponent.mana());
        assertTrue(opponent.hand().isEmpty());
    }

    @Test
    void shouldNotAllowManaCostToGoBelowZero() {
        // GIVEN
        CardInstance fireball = new CardInstance(FIREBALL_ID, "FIREBALL", 0, -999, 0, 0);
        GameState state = game(P1_ID, 30, 3, List.of(fireball), 4);
        GameCommand cmd = new PlayCardCommand(P1_ID, P2_ID, fireball.card());

        // WHEN
        GameState result = engine.makeMove(state, cmd).get();

        // THEN
        PlayerState caster = result.getPlayer(P1_ID).get();
        assertEquals(3, caster.mana());
    }

    @Test
    void shouldReturnNotPlayerTurnErrorWhenNotActivePlayer() {
        // GIVEN
        CardInstance fireball = new CardInstance(
                FIREBALL_ID,
                "FIREBALL",
                0,
                0,
                0,
                0
        );
        GameState state = game(P2_ID, 30, 3, List.of(fireball), 20);
        PlayCardCommand cmd = new PlayCardCommand(P1_ID, P2_ID, FIREBALL_ID);

        // WHEN
        Either<GameError, GameState> result = engine.makeMove(state, cmd);

        // THEN
        assertTrue(result.isLeft());
        assertEquals(new GameError.NotPlayerTurn(), result.getLeft());
    }

    @Test
    void shouldReturnNotEnoughManaErrorWhenManaIsTooLow() {
        // GIVEN
        CardInstance fireball = new CardInstance(
                FIREBALL_ID,
                "FIREBALL",
                0,
                999,
                0,
                0
        );
        GameState state = game(P1_ID, 30, 1, List.of(fireball), 20);
        PlayCardCommand cmd = new PlayCardCommand(P1_ID, P2_ID, FIREBALL_ID);

        // WHEN
        Either<GameError, GameState> result = engine.makeMove(state, cmd);

        // THEN
        assertTrue(result.isLeft());
        assertEquals(new GameError.NotEnoughMana(), result.getLeft());
    }

    @Test
    void shouldReturnCardNotFoundErrorWhenCardNotInHand() {
        GameState state = game(P1_ID, 30, 3, List.of(), 20);
        PlayCardCommand cmd = new PlayCardCommand(P1_ID, P2_ID, FIREBALL_ID);

        // WHEN
        Either<GameError, GameState> result = engine.makeMove(state, cmd);

        // THEN
        assertTrue(result.isLeft());
        assertEquals(new GameError.CardNotFoundInHand(), result.getLeft());
    }

    @ParameterizedTest(name = "P1 deck size: {0}, P2 deck size: {1} -> Expected DeckTooSmall")
    @CsvSource({
            "4, 5",
            "5, 4",
            "3, 3"
    })
    void shouldReturnDeckTooSmallErrorWhenAnyPlayerHasInsufficientDeckSize(int p1DeckSize, int p2DeckSize) {
        // GIVEN
        GameRules rules = GameRules.standard();

        Player p1 = createDummyPlayer("P1", p1DeckSize);
        Player p2 = createDummyPlayer("P2", p2DeckSize);

        // WHEN
        Either<GameError, GameState> result = engine.startNewGame(p1, p2, rules);

        // THEN
        assertTrue(result.isLeft());
        assertEquals(new GameError.DeckTooSmall(), result.getLeft());
    }

    @Test
    void shouldEndTurnAndAdvanceToNextPlayer() {
        // GIVEN
        GameState state = game(P1_ID, 30, 1, List.of(), 30);
        GameCommand cmd = new EndTurnCommand(P1_ID);

        // WHEN
        Either<GameError, GameState> result = engine.makeMove(state, cmd);

        // THEN
        assertTrue(result.isRight());
        GameState nextState = result.get();
        assertEquals(P2_ID, nextState.activePlayerId());
        assertEquals(2, nextState.turnNumber());
        assertEquals(GameRules.standard().startingMana(), nextState.getPlayer(P1_ID).get().mana());
    }

    @Test
    void shouldReturnGameEndedErrorWhenGameIsAlreadyFinished() {
        // GIVEN
        GameState finishedState = game(P1_ID, 30, 3, List.of(), 0)
                .finishGame(new PlayerState(P1_ID, 30, 3, List.of(), List.of(), List.of()));
        GameCommand cmd = new EndTurnCommand(P1_ID);

        // WHEN
        Either<GameError, GameState> result = engine.makeMove(finishedState, cmd);

        // THEN
        assertTrue(result.isLeft());
        assertEquals(new GameError.GameEnded(), result.getLeft());
    }

    @Test
    void shouldReturnPlayerNotInGameErrorWhenTargetIsInvalid() {
        // GIVEN
        CardInstance fireball = new CardInstance(FIREBALL_ID, "FIREBALL", 4, 2, 0, 0);
        GameState state = game(P1_ID, 30, 3, List.of(fireball), 20);
        UUID outsiderId = UUID.randomUUID();
        GameCommand cmd = new PlayCardCommand(P1_ID, outsiderId, FIREBALL_ID);

        // WHEN
        Either<GameError, GameState> result = engine.makeMove(state, cmd);

        // THEN
        assertTrue(result.isLeft());
        assertEquals(new GameError.PlayerNotInGame(), result.getLeft());
    }
}
