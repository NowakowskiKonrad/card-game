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

    record GameEnded() implements GameError {
        @Override
        public String message() {
            return "The game already ended.";
        }
    }

    record PlayerNotInGame() implements GameError {
        @Override
        public String message() {
            return "The player is not a part of game!";
        }
    }

    record SamePlayerMatch() implements GameError {
        @Override
        public String message() {
            return "You can't play against yourself :)";
        }
    }
}
