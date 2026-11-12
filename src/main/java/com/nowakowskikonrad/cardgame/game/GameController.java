package com.nowakowskikonrad.cardgame.game;

import com.nowakowskikonrad.cardgame.domain.model.GameError;
import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import io.vavr.control.Either;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
public class GameController {
    private final GameService gameService;

    @PostMapping
    public ResponseEntity<?> startMatch(@RequestBody UUID player1, @RequestBody UUID player2) {
        Either<GameError, UUID> result = gameService.startMatch(player1, player2);

        return result.fold(
                this::handleGameError,
                ResponseEntity::ok
        );
    }

    @PostMapping("/{matchId}/move")
    public ResponseEntity<?> makeMove(@PathVariable UUID gameId, @RequestBody GameCommand command) {
        Either<GameError, UUID> result = gameService.makeMove(gameId, command);

        return result.fold(
                this::handleGameError,
                ResponseEntity::ok
        );
    }

    private ResponseEntity<?> handleGameError(GameError gameError) {
        var problem = switch (gameError) {
            case GameError.DeckTooSmall e ->
                    ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.message());
            case GameError.CardNotFoundInHand e ->
                    ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.message());
            case GameError.NotEnoughMana e ->
                    ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.message());
            case GameError.NotPlayerTurn e ->
                    ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.message());
            case GameError.GameEnded e ->
                    ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.message());
            case GameError.PlayerNotInGame e ->
                    ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.message());
        };

        return ResponseEntity.status(problem.getStatus()).body(problem);
    }
}
