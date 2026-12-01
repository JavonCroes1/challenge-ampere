package nl.ampere.data;

import nl.ampere.model.Afschakeling;
import nl.ampere.model.Apparaat;
import nl.ampere.model.Bron;
import nl.ampere.model.EindReden;
import nl.ampere.model.Gebouw;
import nl.ampere.model.Gebruiker;
import nl.ampere.model.Instellingswijziging;
import nl.ampere.model.Meting;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Alle data van Ampère. De schermen praten alleen met deze interface.
 * Nu is dat {@link NepData}, later een database. Haal hem altijd op met {@link Data#get()}.
 *
 * <p>De regels voor privacy en rechten staan hier op één plek:
 * <ul>
 *   <li>De {@code ...Van(Gebruiker)}-methoden geven een beheerder alles en een bewoner alleen
 *       wat bij zijn eigen woning hoort.</li>
 *   <li>Methoden met een parameter {@code door} zijn alleen voor een beheerder; anders volgt een
 *       {@link IllegalStateException}.</li>
 *   <li>Lijsten zijn kopieën die je niet kunt aanpassen.</li>
 * </ul>
 */
public interface AmpereData {

    // ---- Gebouw en instellingen ----

    /** Het gebouw met limiet, weer-aan-onder en max. voorrang. Mag iedereen zien. */
    Gebouw getGebouw();

    /**
     * Wijzigt een instelling van het gebouw en legt de wijziging vast.
     *
     * @param instelling   {@code "Limiet"}, {@code "Weer aan onder"} of {@code "Max. voorrang"}
     * @param nieuweWaarde kW voor limiet en weer-aan-onder, hele minuten voor max. voorrang
     * @throws IllegalStateException    als {@code door} geen beheerder is
     * @throws IllegalArgumentException bij een onbekende instelling, een waarde van 0 of lager,
     *                                  weer-aan-onder niet onder de limiet, of geen hele minuten
     */
    void wijzigInstelling(Gebruiker door, String instelling, double nieuweWaarde);

    /**
     * Alle instellingswijzigingen, nieuwste eerst.
     *
     * @throws IllegalStateException als {@code door} geen beheerder is
     */
    List<Instellingswijziging> getInstellingswijzigingen(Gebruiker door);

    // ---- Gebruikers ----

    /** De gebruiker met deze gebruikersnaam, of {@code null} als hij niet bestaat. */
    Gebruiker zoekGebruiker(String gebruikersnaam);

    /**
     * Alle gebruikers.
     *
     * @throws IllegalStateException als {@code door} geen beheerder is
     */
    List<Gebruiker> getGebruikers(Gebruiker door);

    // ---- Apparaten ----

    /**
     * Alle apparaten, zonder privacyfilter.
     * <b>Alleen voor de scheduler en de seriële koppeling, nooit in een scherm.</b>
     * Schermen gebruiken {@link #getApparatenVan(Gebruiker)}.
     */
    List<Apparaat> getApparaten();

    /** Apparaten die {@code g} mag zien: alles voor een beheerder, alleen de eigen woning voor een bewoner. */
    List<Apparaat> getApparatenVan(Gebruiker g);

    /** Is er een pauze die nog loopt voor dit apparaat? */
    boolean isGepauzeerd(Apparaat a);

    // ---- Metingen ----

    /** De nieuwste meting, of {@code null} als er nog geen is. */
    Meting getLaatsteMeting();

    /** Metingen vanaf {@code van} (telt mee) tot {@code tot} (telt niet mee), oud naar nieuw. */
    List<Meting> getMetingen(LocalDateTime van, LocalDateTime tot);

    /** Voegt een meting toe met tijdstip nu. */
    void voegMetingToe(double totaalKw, Bron bron);

    // ---- Pauzes ----

    /**
     * Alle pauzes, nieuwste eerst, zonder privacyfilter.
     * <b>Alleen voor de scheduler, nooit in een scherm.</b>
     * Schermen gebruiken {@link #getAfschakelingenVan(Gebruiker)}.
     */
    List<Afschakeling> getAfschakelingen();

    /** Pauzes die {@code g} mag zien (zelfde regel als {@link #getApparatenVan(Gebruiker)}), nieuwste eerst. */
    List<Afschakeling> getAfschakelingenVan(Gebruiker g);

    /**
     * Start een pauze met start nu en de huidige limiet van het gebouw.
     *
     * @param gemetenKw het verbruik op het moment van uitzetten
     * @throws IllegalStateException als het apparaat al gepauzeerd is
     */
    Afschakeling startAfschakeling(Apparaat a, double gemetenKw);

    /**
     * Beëindigt een pauze met eind nu.
     *
     * @throws IllegalStateException als de pauze al beëindigd is
     */
    void beeindigAfschakeling(Afschakeling af, EindReden reden);
}
