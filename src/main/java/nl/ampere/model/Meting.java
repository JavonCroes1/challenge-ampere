package nl.ampere.model;

import java.time.LocalDateTime;

/** Eén meting van het totale verbruik van het gebouw. Verandert nooit. */
public class Meting {
    private final int id;
    private final LocalDateTime tijdstip;
    private final double totaalKw;
    private final Bron bron;

    public Meting(int id, LocalDateTime tijdstip, double totaalKw, Bron bron) {
        this.id = id;
        this.tijdstip = tijdstip;
        this.totaalKw = totaalKw;
        this.bron = bron;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getTijdstip() {
        return tijdstip;
    }

    public double getTotaalKw() {
        return totaalKw;
    }

    public Bron getBron() {
        return bron;
    }
}
