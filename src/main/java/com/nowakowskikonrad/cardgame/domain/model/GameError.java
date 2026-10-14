package com.nowakowskikonrad.cardgame.domain.model;

public sealed interface GameError {
    String message();

    record CardNotFoundInHand() implements GameError {
        @Override
        public String message() {
            return "Card not found in hand!";
        }
    }

    record NotPlayerTurn() implements GameError {
        @Override
        public String message() {
            return "It's not your turn!";
        }
    }

    record NotEnoughMana() implements GameError {
        @Override
        public String message() {
            return "Not enough mana!";
        }
    }

    record DeckTooSmall() implements GameError {
        @Override
        public String message() {
            return "Deck too small to start the game!";
        }
    }
}
