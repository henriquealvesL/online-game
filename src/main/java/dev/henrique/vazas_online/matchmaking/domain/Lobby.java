package dev.henrique.vazas_online.matchmaking.domain;

import dev.henrique.vazas_online.matchmaking.domain.exception.PlayerAlreadyQueuedException;

import java.util.*;

public class Lobby {
    private static final int GROUP_SIZE = 4;
    private final SequencedMap<UUID, Ticket> waiting = new LinkedHashMap<>();

    public Optional<List<Ticket>> join(Ticket ticket){
        Objects.requireNonNull(ticket);

        if (waiting.containsKey(ticket.getPlayerId())){
            throw new PlayerAlreadyQueuedException("Player already in queue: " + ticket.getPlayerId());
        }

        waiting.putLast(ticket.getPlayerId(), ticket);

        if (waiting.size() < GROUP_SIZE){
            return Optional.empty();
        }

        List<Ticket> group = new ArrayList<>();
        for (int i = 0; i < GROUP_SIZE; i++){
            group.add(waiting.pollFirstEntry().getValue());
        }

        return Optional.of(List.copyOf(group));
    }

    public boolean leave(UUID playerId) {
        return waiting.remove(playerId) != null;
    }

    public int size(){
        return waiting.size();
    }
}
