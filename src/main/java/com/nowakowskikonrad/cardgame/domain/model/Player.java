package com.nowakowskikonrad.cardgame.domain.model;

import java.util.List;
import java.util.UUID;

public record Player(UUID id, String name, List<CardInstance> deck) {
    public Player(UUID id, String name, List<CardInstance> deck) {
        if (id == null) {
            id = UUID.randomUUID();
        }
        this.id = id;
        this.name = name;
        this.deck = List.copyOf(deck);
    }
}
