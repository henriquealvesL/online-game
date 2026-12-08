package dev.henrique.vazas_online.game.domain;

public enum Rank {
    TWO(1),
    THREE(2),
    FOUR(3),
    FIVE(4),
    SIX(5),
    SEVEN(6),
    EIGHT(7),
    NINE(8),
    TEN(9),
    JACK(10),
    QUEEN(11),
    KING(12),
    ACE(13);

    private final int power;

    Rank(int power){
        this.power = power;
    }

    public int getPower() {
        return power;
    }
}
