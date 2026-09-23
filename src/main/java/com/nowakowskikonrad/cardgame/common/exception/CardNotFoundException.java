package com.nowakowskikonrad.cardgame.common.exception;

public class CardNotFoundException extends RuntimeException {
    public CardNotFoundException(long id) {
        super("Card with id " + id + " not found.");
    }
}
