package com.example.solitario;

public final class Card {
    public static final String ANSI_RED   = "\u001b[31m";
    public static final String ANSI_BLACK = "\u001b[30m";
    public static final String ANSI_RESET = "\u001b[0m";

    public final com.example.solitario.Rank rank;
    public final com.example.solitario.Suit suit;
    public final com.example.solitario.Color color;

    public Card(com.example.solitario.Rank rank, com.example.solitario.Suit suit) {
        this.rank = rank;
        this.suit = suit;
        this.color = (suit== com.example.solitario.Suit.HEARTS || suit== com.example.solitario.Suit.DIAMONDS) ? com.example.solitario.Color.RED : com.example.solitario.Color.BLACK;
    }

    public boolean isOneHigher(Card other){ return this.rank.v() == other.rank.v() + 1; }
    public boolean isOneLower(Card other){ return this.rank.v() + 1 == other.rank.v(); }
    public boolean isAltColor(Card other){ return this.color != other.color; }

    private String suitSymbol() {
        return switch (suit) {
            case HEARTS   -> "\u2665"; // ♥
            case DIAMONDS -> "\u2666"; // ♦
            case CLUBS    -> "\u2663"; // ♣
            case SPADES   -> "\u2660"; // ♠
        };
    }

    private String rankText() {
        return switch (rank) {
            case ACE -> "A"; case JACK -> "J"; case QUEEN -> "Q"; case KING -> "K";
            default -> String.valueOf(rank.v());
        };
    }

    public String toAnsi() {
        String colorAnsi = (color== com.example.solitario.Color.RED) ? ANSI_RED : ANSI_BLACK;
        return colorAnsi + rankText() + suitSymbol() + ANSI_RESET;
    }

    @Override public String toString() { return toAnsi(); }
}
