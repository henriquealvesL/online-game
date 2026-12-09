package dev.henrique.vazas_online.matchmaking.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TicketTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-01T12:00:00Z");

    private static Ticket newTicket() {
        return newTicket(UUID.randomUUID());
    }

    private static Ticket newTicket(UUID playerId) {
        return new Ticket(playerId, CREATED_AT);
    }

    @Nested
    @DisplayName("when created")
    class Creation {

        @Test
        void startsWaitingWithoutMatch() {
            Ticket ticket = newTicket();

            assertThat(ticket.getStatus()).isEqualTo(TicketStatus.WAITING);
            assertThat(ticket.getMatchId()).isNull();
        }

        @Test
        void keepsPlayerIdAndCreationTime() {
            UUID playerId = UUID.randomUUID();

            Ticket ticket = newTicket(playerId);

            assertThat(ticket.getPlayerId()).isEqualTo(playerId);
            assertThat(ticket.getCreatedAt()).isEqualTo(CREATED_AT);
        }

        @Test
        void eachTicketHasItsOwnId() {
            UUID playerId = UUID.randomUUID();

            Ticket first = newTicket(playerId);
            Ticket second = newTicket(playerId);

            assertThat(first.getId()).isNotNull();
            assertThat(first.getId()).isNotEqualTo(second.getId());
        }

        @Test
        void rejectsNullPlayerId() {
            assertThatThrownBy(() -> new Ticket(null, CREATED_AT))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        void rejectsNullCreationTime() {
            assertThatThrownBy(() -> new Ticket(UUID.randomUUID(), null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("valid transitions")
    class ValidTransitions {

        @Test
        void matchToMarksAsMatchedAndStoresMatchId() {
            Ticket ticket = newTicket();
            UUID matchId = UUID.randomUUID();

            ticket.matchTo(matchId);

            assertThat(ticket.getStatus()).isEqualTo(TicketStatus.MATCHED);
            assertThat(ticket.getMatchId()).isEqualTo(matchId);
        }

        @Test
        void cancelMarksAsCancelledWithoutMatch() {
            Ticket ticket = newTicket();

            ticket.cancel();

            assertThat(ticket.getStatus()).isEqualTo(TicketStatus.CANCELLED);
            assertThat(ticket.getMatchId()).isNull();
        }
    }

    @Nested
    @DisplayName("invalid transitions")
    class InvalidTransitions {

        @Test
        void cannotMatchTwice() {
            Ticket ticket = newTicket();
            UUID firstMatch = UUID.randomUUID();
            ticket.matchTo(firstMatch);

            assertThatThrownBy(() -> ticket.matchTo(UUID.randomUUID()))
                    .isInstanceOf(IllegalStateException.class);
            assertThat(ticket.getMatchId()).isEqualTo(firstMatch);
        }

        @Test
        void cannotCancelMatchedTicket() {
            Ticket ticket = newTicket();
            ticket.matchTo(UUID.randomUUID());

            assertThatThrownBy(ticket::cancel)
                    .isInstanceOf(IllegalStateException.class);
            assertThat(ticket.getStatus()).isEqualTo(TicketStatus.MATCHED);
        }

        @Test
        void cannotMatchCancelledTicket() {
            Ticket ticket = newTicket();
            ticket.cancel();

            assertThatThrownBy(() -> ticket.matchTo(UUID.randomUUID()))
                    .isInstanceOf(IllegalStateException.class);
            assertThat(ticket.getStatus()).isEqualTo(TicketStatus.CANCELLED);
            assertThat(ticket.getMatchId()).isNull();
        }

        @Test
        void cannotCancelTwice() {
            Ticket ticket = newTicket();
            ticket.cancel();

            assertThatThrownBy(ticket::cancel)
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        void rejectsNullMatchIdAndKeepsWaiting() {
            Ticket ticket = newTicket();

            assertThatThrownBy(() -> ticket.matchTo(null))
                    .isInstanceOf(NullPointerException.class);
            assertThat(ticket.getStatus()).isEqualTo(TicketStatus.WAITING);
        }
    }
}
