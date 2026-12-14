package dev.henrique.vazas_online.shared.api.exception;

import dev.henrique.vazas_online.shared.api.dto.ExceptionResponse;
import dev.henrique.vazas_online.game.domain.exception.MatchNotFoundException;
import dev.henrique.vazas_online.matchmaking.domain.exception.PlayerAlreadyQueuedException;
import dev.henrique.vazas_online.matchmaking.domain.exception.TicketNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MatchNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleMatchNotFound(MatchNotFoundException exception){
        return buildResponse(HttpStatus.NOT_FOUND, exception);
    }

    @ExceptionHandler
    public ResponseEntity<ExceptionResponse> handlePlayerAlreadyQueued(PlayerAlreadyQueuedException exception){
        return buildResponse(HttpStatus.CONFLICT, exception);
    }

    @ExceptionHandler
    public ResponseEntity<ExceptionResponse> handleIllegalArgument(IllegalArgumentException exception){
        return buildResponse(HttpStatus.BAD_REQUEST, exception);
    }

    @ExceptionHandler
    public ResponseEntity<ExceptionResponse> handleIllegalState(IllegalStateException exception){
        return buildResponse(HttpStatus.CONFLICT, exception);
    }

    @ExceptionHandler
    public ResponseEntity<ExceptionResponse> handleTicketNotFound(TicketNotFoundException exception){
        return buildResponse(HttpStatus.NOT_FOUND, exception);
    }

    private ResponseEntity<ExceptionResponse> buildResponse(HttpStatus code, RuntimeException exception){
        ExceptionResponse response = new ExceptionResponse(exception.getMessage());
        return ResponseEntity.status(code).body(response);
    }
}
