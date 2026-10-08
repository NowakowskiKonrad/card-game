package com.nowakowskikonrad.cardgame.gamematch;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GameMatchRepository extends JpaRepository<GameMatchEntity, Long> {
    GameMatchEntity findByPublicId(UUID publicId);
}
