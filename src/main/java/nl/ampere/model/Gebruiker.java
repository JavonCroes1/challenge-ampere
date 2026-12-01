package nl.ampere.model;

/**
 * Een gebruiker van de app: een bewoner of een beheerder.
 */
public class Gebruiker {
    private final int id;
    private final String naam;
    private final String gebruikersnaam;
    private String wachtwoordHash;
    private String salt;
    private final Rol rol;
    private final Woning woning;
    private boolean actief;

    public Gebruiker(int id, String naam, String gebruikersnaam, String wachtwoordHash, String salt,
                     Rol rol, Woning woning, boolean actief) {
        this.id = id;
        this.naam = naam;
        this.gebruikersnaam = gebruikersnaam;
        this.wachtwoordHash = wachtwoordHash;
        this.salt = salt;
        this.rol = rol;
        this.woning = woning;
        this.actief = actief;
    }

    public int getId() {
        return id;
    }

    public String getNaam() {
        return naam;
    }

    public String getGebruikersnaam() {
        return gebruikersnaam;
    }

    public String getWachtwoordHash() {
        return wachtwoordHash;
    }

    public void setWachtwoordHash(String wachtwoordHash) {
        this.wachtwoordHash = wachtwoordHash;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public Rol getRol() {
        return rol;
    }

    /** De woning van de gebruiker, of {@code null} bij een beheerder zonder woning. */
    public Woning getWoning() {
        return woning;
    }

    public boolean isActief() {
        return actief;
    }

    public void setActief(boolean actief) {
        this.actief = actief;
    }

    public boolean isBeheerder() {
        return rol == Rol.BEHEERDER;
    }
}
