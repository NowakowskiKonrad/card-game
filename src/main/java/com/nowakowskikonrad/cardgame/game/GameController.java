package com.nowakowskikonrad.cardgame.game;

import com.nowakowskikonrad.cardgame.domain.model.GameError;
import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import com.nowakowskikonrad.cardgame.user.UserPrincipal;
import io.vavr.control.Either;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
public class GameController {
    private final GameService gameService;

    @PostMapping
    public ResponseEntity<?> startMatch(@AuthenticationPrincipal UserPrincipal principal, @RequestBody StartMatchRequest request) {
        if (!principal.getPlayerId().equals(request.player1())
                && !principal.getPlayerId().equals(request.player2()))
            return handleGameError(new GameError.PlayerNotInGame());

        Either<GameError, UUID> result = gameService.startMatch(request.player1(), request.player2());

        return result.fold(
                this::handleGameError,
                ResponseEntity::ok
        );
    }

    @PostMapping("/{matchId}/move")
    public ResponseEntity<?> makeMove(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID matchId, @RequestBody GameCommand command) {
        if (!principal.getPlayerId().equals(command.playerId()))
            return handleGameError(new GameError.NotPlayerTurn());

        Either<GameError, UUID> result = gameService.makeMove(matchId, command);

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
            case GameError.SamePlayerMatch e ->
                    ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.message());
        };

        return ResponseEntity.status(problem.getStatus()).body(problem);
    }
}
