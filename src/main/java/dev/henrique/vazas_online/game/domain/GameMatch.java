package dev.henrique.vazas_online.game.domain;

import java.util.*;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

public class GameMatch {
    private final UUID id = UUID.randomUUID();
    private final List<MatchPlayer> players = new ArrayList<>();
    private GameStatus status;
    private final Deck deck =  new Deck();
    private static final int MAX_PLAYERS = 4;


    private GameMatch(List <UUID> playerIds, long seed){
        validatePlayers(playerIds);

        int seat = 0;
        for (UUID playerId : playerIds){
            MatchPlayer player = new MatchPlayer(playerId, seat);
            players.add(player);

            seat++;
        }

        RandomGenerator rng = RandomGeneratorFactory.of("L64X128MixRandom").create(seed);

        deck.shuffle(rng);
        distribute();

        status = GameStatus.IN_PROGRESS;
    }

    public static GameMatch start(List<UUID> playerIds, long seed) {
        return new GameMatch(playerIds, seed);
    }

    public List<MatchPlayer> getPlayers(){
        return List.copyOf(players);
    }

    private void distribute(){
        for (int i = 0; i < 13; i++){
            for (MatchPlayer player : players){
                Card dealed = deck.draw();
                player.receiveCard(dealed);
            }
        }
    }

    public UUID getId() {
        return id;
    }

    public GameStatus getStatus(){
        return status;
    }

    private void validatePlayers(List<UUID> playerIds){
        Objects.requireNonNull(playerIds, "Player list cannot be null");

        if (playerIds.size() != MAX_PLAYERS) {
            throw new IllegalArgumentException("Match requires " + MAX_PLAYERS + " players, got " + playerIds.size());
        }

        for (UUID id : playerIds){
            Objects.requireNonNull(id, "Player id can't be null");
        }

        if (new HashSet<>(playerIds).size() != MAX_PLAYERS){
            throw  new IllegalArgumentException("Duplicate player ids: "+ playerIds);
        }
    }
}
