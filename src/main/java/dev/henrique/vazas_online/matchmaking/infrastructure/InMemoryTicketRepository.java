package dev.henrique.vazas_online.matchmaking.infrastructure;

import dev.henrique.vazas_online.matchmaking.domain.Ticket;
import dev.henrique.vazas_online.matchmaking.domain.TicketRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryTicketRepository implements TicketRepository {
    Map<UUID, Ticket> tickets = new ConcurrentHashMap<>();

    @Override
    public void save(Ticket ticket) {
        Objects.requireNonNull(ticket);
        tickets.put(ticket.getId(), ticket);
    }

    @Override
    public Optional<Ticket> load(UUID ticketId) {
        Objects.requireNonNull(ticketId);

        return Optional.ofNullable(tickets.get(ticketId));
    }
}
