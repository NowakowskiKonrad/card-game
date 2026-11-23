package com.nowakowskikonrad.cardgame.gamematch;

import com.nowakowskikonrad.cardgame.domain.model.GameStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameMatchRepository extends JpaRepository<GameMatchEntity, Long> {
    Optional<GameMatchEntity> findByPublicId(UUID publicId);
    @EntityGraph(attributePaths = {"player1", "player2"})
    List<GameMatchEntity> findByStatusOrderByCreatedAtDesc(GameStatus status);
}

