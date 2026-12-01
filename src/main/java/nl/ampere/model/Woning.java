package nl.ampere.model;

/** Een woning in het gebouw. */
public class Woning {
    private final int id;
    private final String huisnummer;
    private final Gebouw gebouw;

    public Woning(int id, String huisnummer, Gebouw gebouw) {
        this.id = id;
        this.huisnummer = huisnummer;
        this.gebouw = gebouw;
    }

    public int getId() {
        return id;
    }

    /** Tekst, zodat ook "12A" kan. */
    public String getHuisnummer() {
        return huisnummer;
    }

    public Gebouw getGebouw() {
        return gebouw;
    }
}
