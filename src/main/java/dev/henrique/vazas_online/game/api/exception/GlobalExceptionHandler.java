package dev.henrique.vazas_online.game.api.exception;

import dev.henrique.vazas_online.game.api.dto.ExceptionResponse;
import dev.henrique.vazas_online.game.domain.exception.MatchNotFoundException;
import dev.henrique.vazas_online.game.domain.exception.PlayerAlreadyInMatchException;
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

    @ExceptionHandler(PlayerAlreadyInMatchException.class)
    public ResponseEntity<ExceptionResponse> handlePlayerAlreadyInMatch(PlayerAlreadyInMatchException exception){
        return buildResponse(HttpStatus.CONFLICT, exception);
    }

    private ResponseEntity<ExceptionResponse> buildResponse(HttpStatus code, RuntimeException exception){
        ExceptionResponse response = new ExceptionResponse(exception.getMessage());
        return ResponseEntity.status(code).body(response);
    }
}
