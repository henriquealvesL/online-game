package dev.henrique.vazas_online.game.application;

import dev.henrique.vazas_online.game.domain.GameMatch;
import dev.henrique.vazas_online.game.domain.exception.MatchNotFoundException;
import dev.henrique.vazas_online.game.infrastructure.InMemoryMatchRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MatchService {
    private final InMemoryMatchRepository repository;

    MatchService(InMemoryMatchRepository repository){
        this.repository = repository;
    }

    public GameMatch createMatch(UUID playerId){
        GameMatch match = new GameMatch();
        match.addPlayer(playerId);

        repository.saveMatch(match);

        return match;
    }

    public GameMatch loadMatch(UUID matchId) {
        return repository.findById(matchId).orElseThrow(() -> new MatchNotFoundException(matchId));
    }

    public GameMatch addPlayer(UUID matchId, UUID playerId){
        GameMatch match = repository.findById(matchId).orElseThrow(() -> new MatchNotFoundException(matchId));
        match.addPlayer(playerId);

        return  match;
    }
}
