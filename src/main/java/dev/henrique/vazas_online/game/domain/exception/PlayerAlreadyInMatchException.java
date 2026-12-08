package dev.henrique.vazas_online.game.domain.exception;

public class PlayerAlreadyInMatchException extends RuntimeException {
  public PlayerAlreadyInMatchException(String message) {
    super(message);
  }
}
