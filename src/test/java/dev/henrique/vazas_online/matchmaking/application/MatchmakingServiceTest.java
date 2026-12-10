package dev.henrique.vazas_online.matchmaking.application;

import dev.henrique.vazas_online.game.application.MatchService;
import dev.henrique.vazas_online.matchmaking.domain.Ticket;
import dev.henrique.vazas_online.matchmaking.domain.TicketStatus;
import dev.henrique.vazas_online.matchmaking.domain.exception.PlayerAlreadyQueuedException;
import dev.henrique.vazas_online.matchmaking.domain.exception.TicketNotFoundException;
import dev.henrique.vazas_online.matchmaking.infrastructure.InMemoryTicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MatchmakingServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    /** A match the (mocked) MatchService was asked to create. */
    private record CreatedMatch(UUID matchId, List<UUID> players) {}

    private final Queue<CreatedMatch> createdMatches = new ConcurrentLinkedQueue<>();
    private MatchmakingService service;

    @BeforeEach
    void setUp() {
        MatchService matchService = mock(MatchService.class);
        when(matchService.createMatch(anyList())).thenAnswer(invocation -> {
            List<UUID> players = invocation.getArgument(0);
            UUID matchId = UUID.randomUUID();
            createdMatches.add(new CreatedMatch(matchId, List.copyOf(players)));
            return matchId;
        });

        service = new MatchmakingService(
                new InMemoryTicketRepository(),
                matchService,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static List<UUID> players(int count) {
        return IntStream.range(0, count).mapToObj(i -> UUID.randomUUID()).toList();
    }

    private List<Ticket> joinAll(List<UUID> playerIds) {
        return playerIds.stream().map(service::join).toList();
    }

    private Ticket reload(Ticket ticket) {
        return service.getTicket(ticket.getId());
    }

    private List<CreatedMatch> matches() {
        return List.copyOf(createdMatches);
    }

    @Nested
    @DisplayName("when players join")
    class Joining {

        @Test
        void joinReturnsWaitingTicketForPlayer() {
            UUID playerId = UUID.randomUUID();

            Ticket ticket = service.join(playerId);

            assertThat(ticket.getPlayerId()).isEqualTo(playerId);
            assertThat(ticket.getStatus()).isEqualTo(TicketStatus.WAITING);
            assertThat(ticket.getMatchId()).isNull();
            assertThat(ticket.getCreatedAt()).isEqualTo(NOW);
        }

        @Test
        void joinedTicketCanBeLoadedById() {
            Ticket ticket = service.join(UUID.randomUUID());

            Ticket loaded = service.getTicket(ticket.getId());

            assertThat(loaded.getId()).isEqualTo(ticket.getId());
            assertThat(loaded.getStatus()).isEqualTo(TicketStatus.WAITING);
        }

        @Test
        void noMatchIsCreatedWithFewerThanFourPlayers() {
            List<Ticket> tickets = joinAll(players(3));

            assertThat(matches()).isEmpty();
            assertThat(tickets)
                    .map(MatchmakingServiceTest.this::reload)
                    .extracting(Ticket::getStatus)
                    .containsOnly(TicketStatus.WAITING);
        }

        @Test
        void fourthPlayerCreatesMatchWithPlayersInArrivalOrder() {
            List<UUID> playerIds = players(4);

            joinAll(playerIds);

            assertThat(matches()).singleElement()
                    .extracting(CreatedMatch::players)
                    .isEqualTo(playerIds);
        }

        @Test
        void allFourTicketsAreMatchedToTheCreatedMatch() {
            List<Ticket> tickets = joinAll(players(4));

            UUID matchId = matches().getFirst().matchId();
            assertThat(tickets)
                    .map(MatchmakingServiceTest.this::reload)
                    .allSatisfy(ticket -> {
                        assertThat(ticket.getStatus()).isEqualTo(TicketStatus.MATCHED);
                        assertThat(ticket.getMatchId()).isEqualTo(matchId);
                    });
        }

        @Test
        void fifthPlayerKeepsWaiting() {
            List<Ticket> tickets = joinAll(players(5));

            assertThat(matches()).hasSize(1);
            assertThat(reload(tickets.get(4)).getStatus()).isEqualTo(TicketStatus.WAITING);
        }

        @Test
        void eightPlayersCreateTwoDistinctMatchesInArrivalOrder() {
            List<UUID> playerIds = players(8);

            joinAll(playerIds);

            List<CreatedMatch> matches = matches();
            assertThat(matches).hasSize(2);
            assertThat(matches.get(0).players()).isEqualTo(playerIds.subList(0, 4));
            assertThat(matches.get(1).players()).isEqualTo(playerIds.subList(4, 8));
            assertThat(matches.get(0).matchId()).isNotEqualTo(matches.get(1).matchId());
        }

        @Test
        void rejectsPlayerAlreadyQueued() {
            UUID playerId = UUID.randomUUID();
            service.join(playerId);

            assertThatThrownBy(() -> service.join(playerId))
                    .isInstanceOf(PlayerAlreadyQueuedException.class);
        }

        @Test
        void matchedPlayerCanQueueAgain() {
            List<UUID> playerIds = players(4);
            List<Ticket> firstTickets = joinAll(playerIds);

            Ticket newTicket = service.join(playerIds.getFirst());

            assertThat(newTicket.getId()).isNotEqualTo(firstTickets.getFirst().getId());
            assertThat(newTicket.getStatus()).isEqualTo(TicketStatus.WAITING);
        }

        @Test
        void rejectsNullPlayerId() {
            assertThatThrownBy(() -> service.join(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("when players cancel")
    class Cancelling {

        @Test
        void cancelMarksTicketAsCancelled() {
            Ticket ticket = service.join(UUID.randomUUID());

            service.cancel(ticket.getId());

            assertThat(reload(ticket).getStatus()).isEqualTo(TicketStatus.CANCELLED);
        }

        @Test
        void cancelledPlayerIsNotGrouped() {
            Ticket cancelled = service.join(UUID.randomUUID());
            service.cancel(cancelled.getId());

            List<UUID> others = players(4);
            joinAll(others);

            assertThat(matches()).singleElement()
                    .extracting(CreatedMatch::players)
                    .isEqualTo(others);
            assertThat(reload(cancelled).getStatus()).isEqualTo(TicketStatus.CANCELLED);
            assertThat(reload(cancelled).getMatchId()).isNull();
        }

        @Test
        void cancelledPlayerCanQueueAgain() {
            UUID playerId = UUID.randomUUID();
            Ticket first = service.join(playerId);
            service.cancel(first.getId());

            Ticket second = service.join(playerId);

            assertThat(second.getId()).isNotEqualTo(first.getId());
            assertThat(second.getStatus()).isEqualTo(TicketStatus.WAITING);
        }

        @Test
        void cannotCancelMatchedTicket() {
            List<Ticket> tickets = joinAll(players(4));
            Ticket matched = tickets.getFirst();

            assertThatThrownBy(() -> service.cancel(matched.getId()))
                    .isInstanceOf(IllegalStateException.class);
            assertThat(reload(matched).getStatus()).isEqualTo(TicketStatus.MATCHED);
        }

        @Test
        void cannotCancelTwice() {
            Ticket ticket = service.join(UUID.randomUUID());
            service.cancel(ticket.getId());

            assertThatThrownBy(() -> service.cancel(ticket.getId()))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        void cancellingUnknownTicketThrowsNotFound() {
            assertThatThrownBy(() -> service.cancel(UUID.randomUUID()))
                    .isInstanceOf(TicketNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("when loading tickets")
    class LoadingTickets {

        @Test
        void unknownTicketThrowsNotFound() {
            assertThatThrownBy(() -> service.getTicket(UUID.randomUUID()))
                    .isInstanceOf(TicketNotFoundException.class);
        }

        @Test
        void rejectsNullTicketId() {
            assertThatThrownBy(() -> service.getTicket(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    /**
     * These tests hit the service from many threads at once. Race conditions are
     * probabilistic, so each test is repeated to raise the odds of exposing one.
     * To see them fail, remove `synchronized` from the service methods.
     */
    @Nested
    @DisplayName("under concurrent access")
    class Concurrency {

        private static final int PLAYERS = 100;
        private static final int REPETITIONS = 10;

        /** Starts all tasks at the same instant (on virtual threads) and returns their results in order. */
        private static <T> List<T> runConcurrently(int tasks, IntFunction<T> task) throws Exception {
            CountDownLatch startSignal = new CountDownLatch(1);
            try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
                List<Future<T>> futures = IntStream.range(0, tasks)
                        .mapToObj(i -> executor.submit(() -> {
                            startSignal.await();
                            return task.apply(i);
                        }))
                        .toList();

                startSignal.countDown();

                List<T> results = new ArrayList<>();
                for (Future<T> future : futures) {
                    results.add(future.get(10, TimeUnit.SECONDS)); // rethrows any failure from the task
                }
                return results;
            }
        }

        @RepeatedTest(REPETITIONS)
        void concurrentJoinsFormCompleteMatchesWithoutDuplicates() throws Exception {
            List<UUID> playerIds = players(PLAYERS);

            List<Ticket> tickets = runConcurrently(PLAYERS, i -> service.join(playerIds.get(i)));

            List<CreatedMatch> matches = matches();
            assertThat(matches).hasSize(PLAYERS / 4);

            List<UUID> matchedPlayers = matches.stream().flatMap(m -> m.players().stream()).toList();
            assertThat(matchedPlayers)
                    .doesNotHaveDuplicates()
                    .containsExactlyInAnyOrderElementsOf(playerIds);

            Map<UUID, List<Ticket>> ticketsByMatch = tickets.stream()
                    .map(MatchmakingServiceTest.this::reload)
                    .peek(ticket -> assertThat(ticket.getStatus()).isEqualTo(TicketStatus.MATCHED))
                    .collect(Collectors.groupingBy(Ticket::getMatchId));

            assertThat(ticketsByMatch.keySet())
                    .containsExactlyInAnyOrderElementsOf(matches.stream().map(CreatedMatch::matchId).toList());
            assertThat(ticketsByMatch.values()).allSatisfy(group -> assertThat(group).hasSize(4));
        }

        @RepeatedTest(REPETITIONS)
        void concurrentJoinsAndCancelsNeverMatchCancelledPlayers() throws Exception {
            List<UUID> playerIds = players(PLAYERS);

            // Even-indexed players cancel right after joining; they may lose the race and be matched first.
            List<Ticket> tickets = runConcurrently(PLAYERS, i -> {
                Ticket ticket = service.join(playerIds.get(i));
                if (i % 2 == 0) {
                    try {
                        service.cancel(ticket.getId());
                    } catch (IllegalStateException alreadyMatched) {
                        // valid outcome: the group closed before the cancel arrived
                    }
                }
                return ticket;
            });

            List<Ticket> finalTickets = tickets.stream().map(MatchmakingServiceTest.this::reload).toList();
            Map<TicketStatus, List<Ticket>> byStatus = finalTickets.stream()
                    .collect(Collectors.groupingBy(Ticket::getStatus));
            List<CreatedMatch> matches = matches();

            Set<UUID> cancelledPlayers = byStatus.getOrDefault(TicketStatus.CANCELLED, List.of()).stream()
                    .map(Ticket::getPlayerId)
                    .collect(Collectors.toSet());
            Set<UUID> matchedPlayers = new HashSet<>();
            matches.forEach(match -> matchedPlayers.addAll(match.players()));

            assertThat(matchedPlayers).doesNotContainAnyElementsOf(cancelledPlayers);
            assertThat(byStatus.getOrDefault(TicketStatus.MATCHED, List.of())).hasSize(matches.size() * 4);
            assertThat(byStatus.getOrDefault(TicketStatus.WAITING, List.of())).hasSizeLessThan(4);

            Map<UUID, UUID> matchIdByPlayer = finalTickets.stream()
                    .filter(ticket -> ticket.getStatus() == TicketStatus.MATCHED)
                    .collect(Collectors.toMap(Ticket::getPlayerId, Ticket::getMatchId));
            assertThat(matches).allSatisfy(match ->
                    assertThat(match.players()).allSatisfy(player ->
                            assertThat(matchIdByPlayer.get(player)).isEqualTo(match.matchId())));
        }
    }
}
