package nl.ampere.model;

/**
 * Een apparaat in het gebouw, bijvoorbeeld een laadpunt of de warmtepomp.
 */
public class Apparaat {
    private final int id;
    private final String naam;
    private final String type;
    private double vermogenKw;
    private boolean magUit;
    private Integer uitzetvolgorde;
    private Integer node;
    private final Woning woning;
    private boolean actief;

    public Apparaat(int id, String naam, String type, double vermogenKw, boolean magUit,
                    Integer uitzetvolgorde, Integer node, Woning woning, boolean actief) {
        this.id = id;
        this.naam = naam;
        this.type = type;
        this.vermogenKw = vermogenKw;
        this.magUit = magUit;
        this.uitzetvolgorde = uitzetvolgorde;
        this.node = node;
        this.woning = woning;
        this.actief = actief;
    }

    public int getId() {
        return id;
    }

    public String getNaam() {
        return naam;
    }

    public String getType() {
        return type;
    }

    public double getVermogenKw() {
        return vermogenKw;
    }

    public void setVermogenKw(double vermogenKw) {
        this.vermogenKw = vermogenKw;
    }

    public boolean isMagUit() {
        return magUit;
    }

    public void setMagUit(boolean magUit) {
        this.magUit = magUit;
    }

    /** Volgorde waarin de scheduler uitzet (1 = eerst), of {@code null} als die er niet is. */
    public Integer getUitzetvolgorde() {
        return uitzetvolgorde;
    }

    public void setUitzetvolgorde(Integer uitzetvolgorde) {
        this.uitzetvolgorde = uitzetvolgorde;
    }

    /** Nummer van de micro:bit, of {@code null} als er geen micro:bit aan hangt. */
    public Integer getNode() {
        return node;
    }

    public void setNode(Integer node) {
        this.node = node;
    }

    /** De woning van dit apparaat, of {@code null} als het van het gebouw is. */
    public Woning getWoning() {
        return woning;
    }

    public boolean isActief() {
        return actief;
    }

    public void setActief(boolean actief) {
        this.actief = actief;
    }
}
