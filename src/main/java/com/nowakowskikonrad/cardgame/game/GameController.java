package com.nowakowskikonrad.cardgame.game;

import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
public class GameController {
    private final GameService gameService;

    @PostMapping
    public UUID startMatch(@RequestBody UUID player1, @RequestBody UUID player2) {
        return gameService.startMatch(player1, player2);
    }

    @PostMapping("/{matchId}/move")
    public UUID makeMove(@PathVariable UUID gameId, @RequestBody GameCommand command) {
        return gameService.makeMove(gameId, command);
    }
}
