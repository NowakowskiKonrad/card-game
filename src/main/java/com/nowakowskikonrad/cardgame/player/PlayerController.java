package com.nowakowskikonrad.cardgame.player;

import com.nowakowskikonrad.cardgame.player.dtos.PlayerResponse;
import com.nowakowskikonrad.cardgame.user.UserPrincipal;
import io.vavr.NotImplementedError;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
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

    @GetMapping
    public List<PlayerResponse> getPlayers(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return playerService.getPlayers(userPrincipal.getPlayerId());
    }
}
