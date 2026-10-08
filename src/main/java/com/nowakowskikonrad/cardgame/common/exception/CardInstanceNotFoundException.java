package com.nowakowskikonrad.cardgame.common.exception;

import java.util.UUID;

public class CardInstanceNotFoundException extends RuntimeException {
    public CardInstanceNotFoundException(UUID id) {
        super("Card with id " + id + " not found.");
    }
}
