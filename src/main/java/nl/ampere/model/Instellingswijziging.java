package nl.ampere.model;

import java.time.LocalDateTime;

/** Een wijziging van een gebouwinstelling door een beheerder. Verandert nooit. */
public class Instellingswijziging {
    private final int id;
    private final LocalDateTime tijdstip;
    private final Gebouw gebouw;
    private final Gebruiker gebruiker;
    private final String instelling;
    private final String oudeWaarde;
    private final String nieuweWaarde;

    public Instellingswijziging(int id, LocalDateTime tijdstip, Gebouw gebouw, Gebruiker gebruiker,
                                String instelling, String oudeWaarde, String nieuweWaarde) {
        this.id = id;
        this.tijdstip = tijdstip;
        this.gebouw = gebouw;
        this.gebruiker = gebruiker;
        this.instelling = instelling;
        this.oudeWaarde = oudeWaarde;
        this.nieuweWaarde = nieuweWaarde;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getTijdstip() {
        return tijdstip;
    }

    public Gebouw getGebouw() {
        return gebouw;
    }

    /** Wie de wijziging deed. */
    public Gebruiker getGebruiker() {
        return gebruiker;
    }

    /** Bijvoorbeeld "Limiet", "Weer aan onder" of "Max. voorrang". */
    public String getInstelling() {
        return instelling;
    }

    /** Oude waarde als tekst, bijvoorbeeld "7,5". */
    public String getOudeWaarde() {
        return oudeWaarde;
    }

    /** Nieuwe waarde als tekst, bijvoorbeeld "8,0". */
    public String getNieuweWaarde() {
        return nieuweWaarde;
    }
}
