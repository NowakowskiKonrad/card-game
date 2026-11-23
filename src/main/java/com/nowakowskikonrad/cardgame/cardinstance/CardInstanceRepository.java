package com.nowakowskikonrad.cardgame.cardinstance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CardInstanceRepository extends JpaRepository<CardInstanceEntity, Long> {
    List<CardInstanceEntity> findByPlayerPublicId(UUID playerEntity);
    Optional<CardInstanceEntity> findByPublicId(UUID publicId);
    long countByPlayerPublicId(UUID playerPublicId);
    Optional<CardInstanceEntity> findByPublicIdAndPlayerPublicId(UUID publicId, UUID playerPublicId);
}
