package dev.henrique.vazas_online.game.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

import static org.assertj.core.api.Assertions.assertThat;

class DeckTest {

    private static RandomGenerator rng(long seed) {
        return RandomGeneratorFactory.of("L64X128MixRandom").create(seed);
    }

    private static List<Card> drawAll(Deck deck) {
        List<Card> drawn = new ArrayList<>();
        while (deck.remainingCards() > 0) {
            drawn.add(deck.draw());
        }
        return drawn;
    }

    @Test
    void newDeckHasFiftyTwoDistinctCards() {
        Deck deck = new Deck();

        assertThat(deck.remainingCards()).isEqualTo(52);
        assertThat(drawAll(deck)).hasSize(52).doesNotHaveDuplicates();
    }

    @Test
    void drawRemovesCardFromDeck() {
        Deck deck = new Deck();

        deck.draw();

        assertThat(deck.remainingCards()).isEqualTo(51);
    }

    @Test
    void sameSeedProducesSameOrder() {
        Deck first = new Deck();
        Deck second = new Deck();

        first.shuffle(rng(7L));
        second.shuffle(rng(7L));

        assertThat(drawAll(first)).isEqualTo(drawAll(second));
    }

    @Test
    void shuffleChangesOriginalOrder() {
        Deck untouched = new Deck();
        Deck shuffled = new Deck();

        shuffled.shuffle(rng(7L));

        assertThat(drawAll(shuffled)).isNotEqualTo(drawAll(untouched));
    }
}
