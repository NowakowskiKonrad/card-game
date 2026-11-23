package com.nowakowskikonrad.cardgame.player;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerRepository extends JpaRepository<PlayerEntity, Long> {
    Optional<PlayerEntity> findByPublicId(UUID publicId);
    boolean existsByPublicId(UUID publicId);

    PlayerEntity getByPublicId(UUID uuid);
    List<PlayerEntity> findByPublicIdNot(UUID publicId);
}
