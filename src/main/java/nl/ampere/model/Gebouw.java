package nl.ampere.model;

/**
 * Het gebouw met zijn instellingen. Alleen de drie instellingen kunnen veranderen.
 */
public class Gebouw {
    private final int id;
    private final String naam;
    private final String adres;
    private double limietKw;
    private double weerAanOnderKw;
    private int maxVoorrangsduurMin;

    public Gebouw(int id, String naam, String adres, double limietKw, double weerAanOnderKw,
                  int maxVoorrangsduurMin) {
        this.id = id;
        this.naam = naam;
        this.adres = adres;
        this.limietKw = limietKw;
        this.weerAanOnderKw = weerAanOnderKw;
        this.maxVoorrangsduurMin = maxVoorrangsduurMin;
    }

    public int getId() {
        return id;
    }

    public String getNaam() {
        return naam;
    }

    public String getAdres() {
        return adres;
    }

    public double getLimietKw() {
        return limietKw;
    }

    public void setLimietKw(double limietKw) {
        this.limietKw = limietKw;
    }

    public double getWeerAanOnderKw() {
        return weerAanOnderKw;
    }

    public void setWeerAanOnderKw(double weerAanOnderKw) {
        this.weerAanOnderKw = weerAanOnderKw;
    }

    /** Maximale voorrangsduur in minuten (het scherm toont uren). */
    public int getMaxVoorrangsduurMin() {
        return maxVoorrangsduurMin;
    }

    public void setMaxVoorrangsduurMin(int maxVoorrangsduurMin) {
        this.maxVoorrangsduurMin = maxVoorrangsduurMin;
    }
}
