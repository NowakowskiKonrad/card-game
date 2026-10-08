package com.nowakowskikonrad.cardgame.gamelog;

import org.springframework.data.jpa.repository.JpaRepository;

public interface GameLogRepository extends JpaRepository<GameLogEntity, Long> {
}
