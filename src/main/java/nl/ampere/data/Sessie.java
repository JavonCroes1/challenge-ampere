package nl.ampere.data;

import nl.ampere.model.Gebruiker;

/**
 * Wie er nu is ingelogd. Schermen gebruiken bijvoorbeeld
 * {@code Data.get().getApparatenVan(Sessie.getGebruiker())}.
 */
public final class Sessie {

    // Voorlopig, tot het inlogscherm af is: Thijs (beheerder), zodat iedereen alles kan testen.
    // Bewonerskant testen? Zet tijdelijk "jan" (niet committen).
    private static Gebruiker gebruiker = Data.get().zoekGebruiker("thijs");

    private Sessie() {
    }

    public static Gebruiker getGebruiker() {
        return gebruiker;
    }

    /** Na het inloggen (Daniel). {@code null} = uitgelogd. */
    public static void setGebruiker(Gebruiker g) {
        gebruiker = g;
    }

    public static boolean isIngelogd() {
        return gebruiker != null;
    }
}
