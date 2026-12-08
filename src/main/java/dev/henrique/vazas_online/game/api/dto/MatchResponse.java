package dev.henrique.vazas_online.game.api.dto;

import dev.henrique.vazas_online.game.domain.GameStatus;

import java.util.UUID;

public record MatchResponse(UUID id, GameStatus status, int playerCount) {
}
