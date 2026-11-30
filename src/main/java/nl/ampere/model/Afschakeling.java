package nl.ampere.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Een pauze: een apparaat dat is uitgezet omdat het verbruik boven de limiet kwam.
 */
public class Afschakeling {
    private final int id;
    private final Apparaat apparaat;
    private final LocalDateTime start;
    private LocalDateTime eind;
    private EindReden eindReden;
    private final double gemetenKw;
    private final double limietKw;

    /**
     * @param eind      {@code null} als de pauze nog loopt
     * @param eindReden {@code null} zolang de pauze loopt
     * @param gemetenKw verbruik op het moment van uitzetten
     * @param limietKw  limiet op het moment van uitzetten
     */
    public Afschakeling(int id, Apparaat apparaat, LocalDateTime start, LocalDateTime eind,
                        EindReden eindReden, double gemetenKw, double limietKw) {
        this.id = id;
        this.apparaat = apparaat;
        this.start = start;
        this.eind = eind;
        this.eindReden = eindReden;
        this.gemetenKw = gemetenKw;
        this.limietKw = limietKw;
    }

    public int getId() {
        return id;
    }

    public Apparaat getApparaat() {
        return apparaat;
    }

    public LocalDateTime getStart() {
        return start;
    }

    /** Het einde, of {@code null} als de pauze nog loopt. */
    public LocalDateTime getEind() {
        return eind;
    }

    /** De reden van het einde, of {@code null} als de pauze nog loopt. */
    public EindReden getEindReden() {
        return eindReden;
    }

    public double getGemetenKw() {
        return gemetenKw;
    }

    public double getLimietKw() {
        return limietKw;
    }

    /** Loopt de pauze nog? */
    public boolean isOpen() {
        return eind == null;
    }

    /** Duur tot het einde, of tot nu als de pauze nog loopt. Wordt berekend, niet opgeslagen. */
    public Duration getDuur() {
        LocalDateTime tot = isOpen() ? LocalDateTime.now() : eind;
        return Duration.between(start, tot);
    }

    /**
     * Beëindigt de pauze. Eind en reden worden altijd samen gezet.
     *
     * @throws IllegalStateException als de pauze al beëindigd is
     */
    public void beeindig(LocalDateTime eind, EindReden reden) {
        if (!isOpen()) {
            throw new IllegalStateException("Deze pauze is al beëindigd");
        }
        if (eind == null || reden == null) {
            throw new IllegalArgumentException("Eind en reden zijn allebei nodig");
        }
        this.eind = eind;
        this.eindReden = reden;
    }
}
