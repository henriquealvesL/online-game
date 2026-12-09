package dev.henrique.vazas_online.matchmaking.domain;

import dev.henrique.vazas_online.matchmaking.domain.exception.PlayerAlreadyQueuedException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LobbyTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-01T12:00:00Z");

    private final Lobby lobby = new Lobby();

    private static Ticket newTicket() {
        return newTicket(UUID.randomUUID());
    }

    private static Ticket newTicket(UUID playerId) {
        return new Ticket(playerId, CREATED_AT);
    }

    private static List<Ticket> newTickets(int count) {
        return IntStream.range(0, count).mapToObj(i -> newTicket()).toList();
    }

    /** Joins every ticket and returns the result of the last join. */
    private Optional<List<Ticket>> joinAll(List<Ticket> tickets) {
        Optional<List<Ticket>> last = Optional.empty();
        for (Ticket ticket : tickets) {
            last = lobby.join(ticket);
        }
        return last;
    }

    @Nested
    @DisplayName("when players join")
    class Joining {

        @Test
        void newLobbyIsEmpty() {
            assertThat(lobby.size()).isZero();
        }

        @Test
        void singlePlayerFormsNoGroup() {
            Optional<List<Ticket>> group = lobby.join(newTicket());

            assertThat(group).isEmpty();
            assertThat(lobby.size()).isEqualTo(1);
        }

        @Test
        void firstThreePlayersFormNoGroup() {
            for (Ticket ticket : newTickets(3)) {
                assertThat(lobby.join(ticket)).isEmpty();
            }

            assertThat(lobby.size()).isEqualTo(3);
        }

        @Test
        void fourthPlayerFormsGroupInArrivalOrder() {
            List<Ticket> tickets = newTickets(4);

            Optional<List<Ticket>> group = joinAll(tickets);

            assertThat(group).hasValueSatisfying(players ->
                    assertThat(players).containsExactlyElementsOf(tickets));
            assertThat(lobby.size()).isZero();
        }

        @Test
        void fifthPlayerKeepsWaitingAndLeadsNextGroup() {
            List<Ticket> firstFive = newTickets(5);
            joinAll(firstFive);

            assertThat(lobby.size()).isEqualTo(1);

            List<Ticket> nextThree = newTickets(3);
            Optional<List<Ticket>> secondGroup = joinAll(nextThree);

            assertThat(secondGroup).hasValueSatisfying(players ->
                    assertThat(players).containsExactly(
                            firstFive.get(4), nextThree.get(0), nextThree.get(1), nextThree.get(2)));
            assertThat(lobby.size()).isZero();
        }

        @Test
        void groupedPlayersCanQueueAgain() {
            List<Ticket> tickets = newTickets(4);
            joinAll(tickets);

            Ticket newTicketForSamePlayer = newTicket(tickets.getFirst().getPlayerId());

            assertThat(lobby.join(newTicketForSamePlayer)).isEmpty();
            assertThat(lobby.size()).isEqualTo(1);
        }

        @Test
        void joiningDoesNotChangeTicketStatus() {
            List<Ticket> tickets = newTickets(4);

            joinAll(tickets);

            assertThat(tickets)
                    .extracting(Ticket::getStatus)
                    .containsOnly(TicketStatus.WAITING);
        }
    }

    @Nested
    @DisplayName("when joining is invalid")
    class InvalidJoin {

        @Test
        void rejectsPlayerAlreadyInQueue() {
            UUID playerId = UUID.randomUUID();
            lobby.join(newTicket(playerId));

            assertThatThrownBy(() -> lobby.join(newTicket(playerId)))
                    .isInstanceOf(PlayerAlreadyQueuedException.class);
            assertThat(lobby.size()).isEqualTo(1);
        }

        @Test
        void rejectsSameTicketTwice() {
            Ticket ticket = newTicket();
            lobby.join(ticket);

            assertThatThrownBy(() -> lobby.join(ticket))
                    .isInstanceOf(PlayerAlreadyQueuedException.class);
            assertThat(lobby.size()).isEqualTo(1);
        }

        @Test
        void rejectsNullTicket() {
            assertThatThrownBy(() -> lobby.join(null))
                    .isInstanceOf(NullPointerException.class);
            assertThat(lobby.size()).isZero();
        }
    }

    @Nested
    @DisplayName("when players leave")
    class Leaving {

        @Test
        void leaveRemovesWaitingPlayer() {
            Ticket ticket = newTicket();
            lobby.join(ticket);

            boolean left = lobby.leave(ticket.getPlayerId());

            assertThat(left).isTrue();
            assertThat(lobby.size()).isZero();
        }

        @Test
        void leaveReturnsFalseForPlayerNotInQueue() {
            lobby.join(newTicket());

            boolean left = lobby.leave(UUID.randomUUID());

            assertThat(left).isFalse();
            assertThat(lobby.size()).isEqualTo(1);
        }

        @Test
        void playerWhoLeftIsNotGrouped() {
            List<Ticket> firstThree = newTickets(3);
            joinAll(firstThree);
            lobby.leave(firstThree.get(1).getPlayerId());

            List<Ticket> nextTwo = newTickets(2);
            Optional<List<Ticket>> group = joinAll(nextTwo);

            assertThat(group).hasValueSatisfying(players ->
                    assertThat(players).containsExactly(
                            firstThree.get(0), firstThree.get(2), nextTwo.get(0), nextTwo.get(1)));
        }

        @Test
        void playerCanRejoinAfterLeaving() {
            UUID playerId = UUID.randomUUID();
            lobby.join(newTicket(playerId));
            lobby.leave(playerId);

            Optional<List<Ticket>> group = lobby.join(newTicket(playerId));

            assertThat(group).isEmpty();
            assertThat(lobby.size()).isEqualTo(1);
        }

        @Test
        void rejoiningMovesPlayerToEndOfQueue() {
            List<Ticket> firstThree = newTickets(3);
            joinAll(firstThree);

            UUID firstPlayer = firstThree.get(0).getPlayerId();
            lobby.leave(firstPlayer);
            Ticket rejoined = newTicket(firstPlayer);
            lobby.join(rejoined);

            Ticket fourth = newTicket();
            Optional<List<Ticket>> group = lobby.join(fourth);

            assertThat(group).hasValueSatisfying(players ->
                    assertThat(players).containsExactly(
                            firstThree.get(1), firstThree.get(2), rejoined, fourth));
        }
    }
}
