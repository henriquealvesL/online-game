package dev.henrique.vazas_online.game.domain;

import java.util.UUID;

public class MatchPlayer {
    private final UUID id;
    private final Hand hand;
    private final int seat;
    private int penaltyPoints;

    MatchPlayer(UUID id, int seat){
        this.id = id;
        this.hand = new Hand();
        this.seat = seat;
    }

    public int getSeat() {
        return seat;
    }

    public UUID getId() {
        return id;
    }

    public int getPenaltyPoints() {
        return penaltyPoints;
    }

    public void receiveCard(Card card){
        if (card != null) hand.addCard(card);
    }

    public void playCard(Card card){
        if (card != null){
            boolean played = hand.removeCard(card);

            if (!played) throw new IllegalStateException("Invalid play");
        }
    }

    public Hand getHand() {
        return hand;
    }

    public void addPenaltyPoints(int points){
        penaltyPoints += points;
    }
}
