package dev.henrique.vazas_online.game.domain;

import dev.henrique.vazas_online.game.domain.exception.PlayerAlreadyInMatchException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class GameMatch {
    private final UUID id = UUID.randomUUID();
    private final List<MatchPlayer> players = new ArrayList<>();
    private GameStatus status;
    private final Deck deck;
    private static final int MAX_PLAYERS = 4;


    public GameMatch(){
        this.status = GameStatus.WAITING_FOR_PLAYERS;
        this.deck = new Deck();
    }

    public void addPlayer(UUID playerId) {

        if (status != GameStatus.WAITING_FOR_PLAYERS) {
            throw new IllegalStateException("Game is not accepting players");
        }

        Objects.requireNonNull(playerId, "Player ID cannot be null");

        if (players.size() >= MAX_PLAYERS) {
            throw new IllegalStateException("Game already has four players");
        }

        boolean alreadyExists = players.stream()
                .anyMatch(player -> player.getId().equals(playerId));

        if (alreadyExists) {
            throw new PlayerAlreadyInMatchException("Player already in the game");
        }

        int seat = players.size();

        MatchPlayer player = new MatchPlayer(playerId, seat);

        players.add(player);
    }

    public void start() {
        if (status != GameStatus.WAITING_FOR_PLAYERS) {
            throw new IllegalStateException("Game cannot be started");
        }

        if (players.size() != MAX_PLAYERS) {
            throw new IllegalStateException("Game requires four players");
        }

        deck.shuffle();
        distribute();

        status = GameStatus.IN_PROGRESS;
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
}
