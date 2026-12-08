package dev.henrique.vazas_online.game.api;

import dev.henrique.vazas_online.game.api.dto.CreateMatchRequest;
import dev.henrique.vazas_online.game.api.dto.MatchResponse;
import dev.henrique.vazas_online.game.application.MatchService;
import dev.henrique.vazas_online.game.domain.GameMatch;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/matches")
public class MatchController {
    private final MatchService matchService;

    public MatchController(MatchService service){
        this.matchService = service;
    }

    @PostMapping
    public ResponseEntity<MatchResponse> createMatch(@RequestBody CreateMatchRequest req){
        GameMatch match = matchService.createMatch(req.playerId());
        MatchResponse response = new MatchResponse(match.getId(), match.getStatus(), match.getPlayers().size());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{matchId}")
    public ResponseEntity<MatchResponse> getMatch(@PathVariable UUID matchId){
        GameMatch match = matchService.loadMatch(matchId);
        MatchResponse response = new MatchResponse(match.getId(), match.getStatus(), match.getPlayers().size());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{matchId}/players")
    public ResponseEntity<MatchResponse> addPlayer(@PathVariable UUID matchId, @RequestBody CreateMatchRequest req){
        GameMatch match = matchService.addPlayer(matchId, req.playerId());

        MatchResponse response = new MatchResponse(match.getId(), match.getStatus(), match.getPlayers().size());
        return  ResponseEntity.ok(response);
    }
}
