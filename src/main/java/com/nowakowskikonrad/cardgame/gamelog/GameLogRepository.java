package com.nowakowskikonrad.cardgame.gamelog;

import com.nowakowskikonrad.cardgame.gamematch.GameMatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GameLogRepository extends JpaRepository<GameLogEntity, Long> {
    Optional<GameLogEntity> findFirstByGameMatchOrderBySequenceNumberDesc(GameMatchEntity gameState);
}
