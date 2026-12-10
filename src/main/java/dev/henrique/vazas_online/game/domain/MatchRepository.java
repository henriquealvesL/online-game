package dev.henrique.vazas_online.game.domain;

import java.util.Optional;
import java.util.UUID;

public interface MatchRepository {
     void saveMatch(GameMatch match);
     Optional<GameMatch> findById(UUID id);
}
