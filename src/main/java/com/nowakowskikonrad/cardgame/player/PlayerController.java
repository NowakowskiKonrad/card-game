package com.nowakowskikonrad.cardgame.player;

import com.nowakowskikonrad.cardgame.player.dto.PlayerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerController {
    private final PlayerService playerService;

    @GetMapping("/{publicId}")
    public PlayerResponse getPlayer(@PathVariable UUID publicId) {
        return playerService.getPlayerByPublicId(publicId);
    }
}
