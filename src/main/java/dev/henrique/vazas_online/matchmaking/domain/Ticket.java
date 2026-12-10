package dev.henrique.vazas_online.matchmaking.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Ticket {
    private final UUID id;
    private final UUID playerId;
    private final Instant createdAt;
    private TicketStatus status;
    private UUID matchId;

    public Ticket(UUID playerId, Instant createdAt){
        this.id = UUID.randomUUID();
        this.playerId = Objects.requireNonNull(playerId, "Player id can't be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created at can't be null");
        this.status = TicketStatus.WAITING;
    }

    public void matchTo(UUID matchId){
        if (status != TicketStatus.WAITING){
            throw new IllegalStateException("Cannot match ticket " + id + " in status " + status);
        }

        this.matchId = Objects.requireNonNull(matchId, "Invalid match id: " + matchId );
        this.status = TicketStatus.MATCHED;
    }

    public void cancel(){
        if (status != TicketStatus.WAITING){
            throw new IllegalStateException("Ticket status invalid to cancel a ticket");
        }

        if(this.matchId != null){
            throw new IllegalStateException("Can't cancel a matched ticket");
        }

        status = TicketStatus.CANCELLED;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public UUID getMatchId() {
        return matchId;
    }
}
