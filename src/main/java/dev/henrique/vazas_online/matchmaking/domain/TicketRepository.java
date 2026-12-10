package dev.henrique.vazas_online.matchmaking.domain;

import java.util.Optional;
import java.util.UUID;

public interface TicketRepository {
    void save(Ticket ticket);
    Optional<Ticket> load(UUID ticketId);
}
