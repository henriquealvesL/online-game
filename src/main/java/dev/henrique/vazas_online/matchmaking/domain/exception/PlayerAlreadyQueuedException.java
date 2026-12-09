package dev.henrique.vazas_online.matchmaking.domain.exception;

public class PlayerAlreadyQueuedException extends RuntimeException {
    public PlayerAlreadyQueuedException(String message) {
        super(message);
    }
}
