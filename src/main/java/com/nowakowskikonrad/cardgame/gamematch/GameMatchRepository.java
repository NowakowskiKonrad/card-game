package com.nowakowskikonrad.cardgame.gamematch;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GameMatchRepository extends JpaRepository<GameMatchEntity, Long> {
    Optional<GameMatchEntity> findByPublicId(UUID publicId);
}
