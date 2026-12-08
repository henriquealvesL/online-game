package dev.henrique.vazas_online.game.domain;

import java.util.LinkedHashSet;
import java.util.Set;

public class Hand {
    Set<Card> cards = new LinkedHashSet<>();

    public void addCard(Card card){
        if (card == null) return;

        boolean added = cards.add(card);
        if (!added) throw new IllegalStateException("Card already exists in hand");
    }

    public boolean removeCard(Card card){
        return cards.remove(card);
    }

    public int size(){
        return cards.size();
    }

    public Set<Card> getCards(){
        return Set.copyOf(cards);
    }
}
