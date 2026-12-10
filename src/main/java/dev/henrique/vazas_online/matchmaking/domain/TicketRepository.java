package dev.henrique.vazas_online.matchmaking.domain;

import java.util.UUID;

public interface TicketRepository {
    void save(Ticket ticket);
    Ticket load(UUID ticketId);
}
