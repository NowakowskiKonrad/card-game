package com.nowakowskikonrad.cardgame.game;

import com.nowakowskikonrad.cardgame.common.exception.GameNotFoundException;
import com.nowakowskikonrad.cardgame.domain.model.GameError;
import com.nowakowskikonrad.cardgame.domain.model.commands.GameCommand;
import com.nowakowskikonrad.cardgame.game.dtos.MatchSummaryResponse;
import com.nowakowskikonrad.cardgame.game.dtos.MatchViewResponse;
import com.nowakowskikonrad.cardgame.user.UserPrincipal;
import io.vavr.NotImplementedError;
import io.vavr.control.Either;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
public class GameController {
    private final GameService gameService;

    @GetMapping("/{matchId}")
    public MatchViewResponse getMatch(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID matchId) {
        return gameService.getMatch(principal.getPlayerId(), matchId)
                .orElseThrow(() -> new GameNotFoundException(matchId));
    }

    @GetMapping
    public List<MatchSummaryResponse> getActiveMatches(@AuthenticationPrincipal UserPrincipal principal) {
        throw new NotImplementedError();
    }

    @PostMapping
    public ResponseEntity<?> startMatch(@AuthenticationPrincipal UserPrincipal principal, @RequestBody StartMatchRequest request) {
        if (!principal.getPlayerId().equals(request.player1())
                && !principal.getPlayerId().equals(request.player2()))
            return handleGameError(new GameError.PlayerNotInGame());

        Either<GameError, MatchViewResponse> result = gameService.startMatch(request.player1(), request.player2());

        return result.fold(
                this::handleGameError,
                ResponseEntity::ok
        );
    }

    @PostMapping("/{matchId}/move")
    public ResponseEntity<?> makeMove(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID matchId, @RequestBody GameCommand command) {
        if (!principal.getPlayerId().equals(command.playerId()))
            return handleGameError(new GameError.NotPlayerTurn());

        Either<GameError, MatchViewResponse> result = gameService.makeMove(matchId, command);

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
