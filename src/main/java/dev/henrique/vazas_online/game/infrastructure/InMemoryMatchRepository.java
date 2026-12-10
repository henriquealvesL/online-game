package dev.henrique.vazas_online.game.infrastructure;

import dev.henrique.vazas_online.game.domain.GameMatch;
import dev.henrique.vazas_online.game.domain.MatchRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryMatchRepository implements MatchRepository {
    private final Map<UUID, GameMatch> matches = new ConcurrentHashMap<>();

    public void saveMatch(GameMatch match){
        if (match == null) {
            throw new IllegalArgumentException("Match can't be null");
        }

        matches.put(match.getId(), match);
    }

    public Optional<GameMatch> findById (UUID id){
        return Optional.ofNullable(matches.get(id));
    }
}
