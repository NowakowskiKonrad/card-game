package com.nowakowskikonrad.cardgame.card;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<CardEntity, Long> {
    Optional<CardEntity> findByName(String name);

    List<CardEntity> findByManaCostLessThanEqual(int manaCost);
}
