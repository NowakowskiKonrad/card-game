package com.nowakowskikonrad.cardgame.player.dtos;

import com.nowakowskikonrad.cardgame.player.PlayerEntity;

import java.util.UUID;

public record PlayerResponse(UUID publicId, String name) {
    static public PlayerResponse fromPlayerEntity(PlayerEntity player) {
        return new PlayerResponse(
                player.getPublicId(),
                player.getName()
        );
    }
}
