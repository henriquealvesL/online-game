package dev.henrique.vazas_online.matchmaking.application;

import dev.henrique.vazas_online.game.application.MatchService;
import dev.henrique.vazas_online.matchmaking.domain.Lobby;
import dev.henrique.vazas_online.matchmaking.domain.Ticket;
import dev.henrique.vazas_online.matchmaking.domain.TicketRepository;
import dev.henrique.vazas_online.matchmaking.domain.exception.TicketNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class MatchmakingService {
    private final Lobby lobby = new Lobby();
    private final TicketRepository tickets;
    private final MatchService matchService;
    private final Clock clock;

    public MatchmakingService(TicketRepository ticketRepository, MatchService matchService, Clock clock){
        this.tickets = ticketRepository;
        this.matchService = matchService;
        this.clock = clock;
    }

    public synchronized Ticket join(UUID playerId){
        Ticket ticket = new Ticket(playerId, clock.instant());
        Optional<List<Ticket>> group = lobby.join(ticket);

        tickets.save(ticket);
        group.ifPresent(this::startMatch);

        return ticket;
    }

    public synchronized Ticket getTicket(UUID ticketId){
        Objects.requireNonNull(ticketId);
        return tickets.load(ticketId).orElseThrow(() -> new TicketNotFoundException("Ticket not found: " + ticketId));
    }

    public synchronized void cancel(UUID ticketId){
        Objects.requireNonNull(ticketId);
        Ticket ticket = tickets.load(ticketId).orElseThrow(() -> new TicketNotFoundException("Ticket not found: " + ticketId));

        ticket.cancel();
        lobby.leave(ticket.getPlayerId());
        tickets.save(ticket);
    }

    private void startMatch(List<Ticket> group){
        UUID matchId = matchService.createMatch(group.stream().map(Ticket::getPlayerId).toList());
        group.forEach(t -> {
            t.matchTo(matchId);
            tickets.save(t);
        });
    }

}
