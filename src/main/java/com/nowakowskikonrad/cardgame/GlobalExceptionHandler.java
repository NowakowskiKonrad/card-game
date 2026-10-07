package com.nowakowskikonrad.cardgame;

import com.nowakowskikonrad.cardgame.common.exception.CardInstanceNotFoundException;
import com.nowakowskikonrad.cardgame.common.exception.CardNotFoundException;
import com.nowakowskikonrad.cardgame.common.exception.PlayerNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(CardNotFoundException.class)
    public ProblemDetail handleCardNotFound(CardNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Card not found.");
        return problemDetail;
    }

    @ExceptionHandler(PlayerNotFoundException.class)
    public ProblemDetail handlePlayerNotFound(PlayerNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Player not found.");
        return problemDetail;
    }

    @ExceptionHandler(CardInstanceNotFoundException.class)
    public ProblemDetail handleCardInstanceNotFound(CardInstanceNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Card instance not found.");
        return problemDetail;
    }
}
