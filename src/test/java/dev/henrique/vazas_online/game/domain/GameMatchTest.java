package dev.henrique.vazas_online.game.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameMatchTest {

    private static final long SEED = 42L;
    private static final int CARDS_PER_PLAYER = 13;
    private static final int DECK_SIZE = 52;

    private static List<UUID> players(int count) {
        return IntStream.range(0, count).mapToObj(i -> UUID.randomUUID()).toList();
    }

    private static List<Set<Card>> handsOf(GameMatch match) {
        return match.getPlayers().stream()
                .map(player -> player.getHand().getCards())
                .toList();
    }

    @Nested
    @DisplayName("when starting a valid match")
    class ValidStart {

        private final List<UUID> playerIds = players(4);
        private final GameMatch match = GameMatch.start(playerIds, SEED);

        @Test
        void startsInProgress() {
            assertThat(match.getStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        }

        @Test
        void containsTheFourGivenPlayers() {
            assertThat(match.getPlayers())
                    .extracting(MatchPlayer::getId)
                    .containsExactlyElementsOf(playerIds);
        }

        @Test
        void seatsFollowListOrder() {
            for (int seat = 0; seat < playerIds.size(); seat++) {
                MatchPlayer player = match.getPlayers().get(seat);

                assertThat(player.getId()).isEqualTo(playerIds.get(seat));
                assertThat(player.getSeat()).isEqualTo(seat);
            }
        }

        @Test
        void dealsThirteenCardsToEachPlayer() {
            assertThat(match.getPlayers())
                    .allSatisfy(player -> assertThat(player.getHand().size()).isEqualTo(CARDS_PER_PLAYER));
        }

        @Test
        void dealsAllFiftyTwoCardsExactlyOnce() {
            List<Card> allDealt = new ArrayList<>();
            handsOf(match).forEach(allDealt::addAll);

            Set<Card> fullDeck = new HashSet<>();
            for (Suit suit : Suit.values()) {
                for (Rank rank : Rank.values()) {
                    fullDeck.add(new Card(suit, rank));
                }
            }

            assertThat(allDealt)
                    .hasSize(DECK_SIZE)
                    .doesNotHaveDuplicates()
                    .containsExactlyInAnyOrderElementsOf(fullDeck);
        }

        @Test
        void exposedPlayerListIsUnmodifiable() {
            List<MatchPlayer> exposed = match.getPlayers();

            assertThatThrownBy(exposed::clear)
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    @DisplayName("shuffle determinism")
    class Determinism {

        private final List<UUID> playerIds = players(4);

        @Test
        void sameSeedProducesSameHands() {
            GameMatch first = GameMatch.start(playerIds, SEED);
            GameMatch second = GameMatch.start(playerIds, SEED);

            assertThat(handsOf(first)).isEqualTo(handsOf(second));
        }

        @Test
        void differentSeedsProduceDifferentHands() {
            GameMatch first = GameMatch.start(playerIds, 1L);
            GameMatch second = GameMatch.start(playerIds, 2L);

            assertThat(handsOf(first)).isNotEqualTo(handsOf(second));
        }
    }

    @Nested
    @DisplayName("when starting with invalid players")
    class InvalidStart {

        @ParameterizedTest(name = "{0} players")
        @ValueSource(ints = {0, 1, 3, 5})
        void rejectsPlayerCountOtherThanFour(int count) {
            assertThatThrownBy(() -> GameMatch.start(players(count), SEED))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void rejectsDuplicatePlayer() {
            UUID repeated = UUID.randomUUID();
            List<UUID> playerIds = List.of(repeated, UUID.randomUUID(), UUID.randomUUID(), repeated);

            assertThatThrownBy(() -> GameMatch.start(playerIds, SEED))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void rejectsNullPlayerList() {
            assertThatThrownBy(() -> GameMatch.start(null, SEED))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        void rejectsNullPlayer() {
            List<UUID> playerIds = Arrays.asList(UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID());

            assertThatThrownBy(() -> GameMatch.start(playerIds, SEED))
                    .isInstanceOf(NullPointerException.class);
        }
    }
}
