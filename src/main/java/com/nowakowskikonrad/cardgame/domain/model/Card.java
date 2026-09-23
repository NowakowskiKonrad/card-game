package com.nowakowskikonrad.cardgame.domain.model;

import java.util.UUID;

// Immutable cards
// Once in DB they cannot be deleted due to historic integrity.
public record Card (UUID id, String name, int manaCost, int damage, String description) {}
