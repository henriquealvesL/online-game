package dev.henrique.vazas_online.game.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private final List<Card> cards = new ArrayList<>();

    Deck(){
        createCards();
    }

    private void createCards(){
        for (Suit suit : Suit.values()){
            for (Rank rank : Rank.values()){
                Card card = new Card(suit, rank);
                cards.add(card);
            }
        }
    }

    public void shuffle(){
        Collections.shuffle(cards);
    }

    public int remainingCards(){
        return cards.size();
    }

    public Card draw(){
        return cards.removeLast();
    }
}
