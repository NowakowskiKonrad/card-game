package com.nowakowskikonrad.cardgame.player;

import com.nowakowskikonrad.cardgame.common.exception.PlayerNotFoundException;
import com.nowakowskikonrad.cardgame.player.dtos.PlayerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlayerService {
    private final PlayerRepository playerRepository;

    public PlayerResponse getPlayerByPublicId(UUID publicId) {
        return playerRepository.findByPublicId(publicId)
                .map(PlayerResponse::fromPlayerEntity)
                .orElseThrow(() -> new PlayerNotFoundException(publicId));
    }

    @Transactional(readOnly = true)
    public List<PlayerResponse> getPlayers(UUID requesterId) {
        return playerRepository.findByPublicIdNot(requesterId)
                .stream()
                .map(PlayerResponse::fromPlayerEntity)
                .toList();
    }
}
