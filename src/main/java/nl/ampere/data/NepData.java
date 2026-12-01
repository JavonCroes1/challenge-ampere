package nl.ampere.data;

import nl.ampere.model.Afschakeling;
import nl.ampere.model.Apparaat;
import nl.ampere.model.Bron;
import nl.ampere.model.EindReden;
import nl.ampere.model.Gebouw;
import nl.ampere.model.Gebruiker;
import nl.ampere.model.Instellingswijziging;
import nl.ampere.model.Meting;
import nl.ampere.model.Rol;
import nl.ampere.model.Woning;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Nepdata met het voorbeeldverhaal, tot de database er is.
 *
 * <p>Het verhaal eindigt altijd op "nu": 18:14 van het verhaal is het moment waarop NepData wordt
 * gemaakt (de app start). Alle tijden schuiven mee, zodat niets in de toekomst ligt.
 *
 * <p>Alle namen zijn verzonnen. Er staan geen leesbare wachtwoorden in.
 */
public class NepData implements AmpereData {

    private static final Locale NL = Locale.forLanguageTag("nl-NL");

    // Het moment waarop het verhaal eindigt (18:14 van het verhaal).
    private final LocalDateTime verhaalNu;
    private final Duration verschuiving;

    private Gebouw gebouw;
    private final List<Woning> woningen = new ArrayList<>();
    private final List<Gebruiker> gebruikers = new ArrayList<>();
    private final List<Apparaat> apparaten = new ArrayList<>();
    private final List<Meting> metingen = new ArrayList<>();
    private final List<Afschakeling> afschakelingen = new ArrayList<>();
    private final List<Instellingswijziging> wijzigingen = new ArrayList<>();

    private int volgendeMetingId = 1;
    private int volgendeAfschakelingId = 1;
    private int volgendeWijzigingId = 1;

    public NepData() {
        verhaalNu = LocalDateTime.now();
        verschuiving = Duration.between(verhaalNu.toLocalDate().atTime(18, 14), verhaalNu);

        maakGebouwEnWoningen();
        maakGebruikers();
        maakApparaten();
        maakMetingen();
        maakPauzes();
        maakWijzigingen();
    }

    // ---------------------------------------------------------------- het voorbeeldverhaal

    /**
     * Tijd in het verhaal, verschoven zodat 18:14 vandaag gelijk is aan "nu".
     * Elke tijd in NepData gaat via deze methode.
     */
    private LocalDateTime t(int dagenTerug, int uur, int minuut) {
        LocalDate dag = verhaalNu.toLocalDate().minusDays(dagenTerug);
        return dag.atTime(uur, minuut).plus(verschuiving);
    }

    private void maakGebouwEnWoningen() {
        gebouw = new Gebouw(1, "De Ampèrehof", "Voltastraat 1, Voorbeeldstad", 8.0, 7.0, 240);
        woningen.add(new Woning(1, "12", gebouw));
        woningen.add(new Woning(2, "7", gebouw));
    }

    private void maakGebruikers() {
        // TODO Daniel: echte hash + salt
        gebruikers.add(new Gebruiker(1, "Thijs van Leeuwen", "thijs", "", "", Rol.BEHEERDER, null, true));
        gebruikers.add(new Gebruiker(2, "Jan de Vries", "jan", "", "", Rol.BEWONER, woning("12"), true));
        gebruikers.add(new Gebruiker(3, "S. Jansen", "sjansen", "", "", Rol.BEWONER, woning("7"), true));
    }

    private void maakApparaten() {
        apparaten.add(new Apparaat(1, "Laadpunt 1", "Laadpunt", 3.7, true, 2, 3, woning("12"), true));
        apparaten.add(new Apparaat(2, "Laadpunt 2", "Laadpunt", 3.7, true, 1, 4, woning("7"), true));
        apparaten.add(new Apparaat(3, "Warmtepomp", "Warmtepomp", 2.0, false, null, null, null, true));
    }

    private void maakMetingen() {
        // Vandaag: basislast + warmtepomp 2,0 + 3,7 per laadpunt dat aan staat.
        meting(16, 0, 6.6);
        meting(16, 15, 6.6);
        meting(16, 30, 6.7);
        meting(16, 40, 10.4);
        meting(16, 41, 6.7);
        meting(17, 0, 6.9);
        meting(17, 15, 7.2);
        meting(17, 30, 7.6);
        meting(17, 45, 8.1);
        meting(17, 46, 4.4);
        meting(17, 55, 4.0);
        meting(18, 5, 3.2);
        meting(18, 6, 6.9);
        meting(18, 14, 6.9);
    }

    private void maakPauzes() {
        Apparaat laadpunt1 = apparaat("Laadpunt 1");
        Apparaat laadpunt2 = apparaat("Laadpunt 2");

        // vandaag
        pauze(laadpunt2, t(0, 16, 41), null, null, 10.4);
        pauze(laadpunt1, t(0, 17, 46), t(0, 18, 5), EindReden.AUTOMATISCH, 8.1);
        // gisteren
        pauze(laadpunt2, t(1, 7, 12), t(1, 7, 58), EindReden.AUTOMATISCH, 8.1);
        pauze(laadpunt2, t(1, 17, 32), t(1, 20, 48), EindReden.AUTOMATISCH, 8.3);
        pauze(laadpunt1, t(1, 18, 5), t(1, 19, 55), EindReden.AUTOMATISCH, 8.2);
        // eergisteren
        pauze(laadpunt2, t(2, 17, 40), t(2, 18, 25), EindReden.VOORRANG, 8.3);
        pauze(laadpunt1, t(2, 17, 58), t(2, 18, 20), EindReden.VOORRANG, 8.2);
        pauze(laadpunt2, t(2, 18, 51), t(2, 21, 32), EindReden.AUTOMATISCH, 11.5);
        // drie dagen terug
        pauze(laadpunt2, t(3, 17, 20), t(3, 17, 52), EindReden.VERBINDING_WEG, 8.2);
    }

    private void maakWijzigingen() {
        wijzigingen.add(new Instellingswijziging(volgendeWijzigingId++, t(5, 10, 0), gebouw,
                zoekGebruiker("thijs"), "Limiet", "7,5", "8,0"));
    }

    private void meting(int uur, int minuut, double kw) {
        metingen.add(new Meting(volgendeMetingId++, t(0, uur, minuut), kw, Bron.SIMULATIE));
    }

    private void pauze(Apparaat a, LocalDateTime start, LocalDateTime eind, EindReden reden, double gemetenKw) {
        afschakelingen.add(new Afschakeling(volgendeAfschakelingId++, a, start, eind, reden, gemetenKw, 8.0));
    }

    private Woning woning(String huisnummer) {
        for (Woning w : woningen) {
            if (w.getHuisnummer().equals(huisnummer)) {
                return w;
            }
        }
        throw new IllegalArgumentException("Geen woning " + huisnummer);
    }

    private Apparaat apparaat(String naam) {
        for (Apparaat a : apparaten) {
            if (a.getNaam().equals(naam)) {
                return a;
            }
        }
        throw new IllegalArgumentException("Geen apparaat " + naam);
    }

    // ---------------------------------------------------------------- regels

    /** Rolcheck vóórdat er data wordt opgehaald of aangepast. */
    private static void controleerBeheerder(Gebruiker door) {
        if (door == null || !door.isBeheerder()) {
            throw new IllegalStateException("Alleen een beheerder mag dit");
        }
    }

    /** Privacy: beheerder ziet alles, bewoner alleen apparaten van zijn eigen woning. */
    private static boolean magZien(Gebruiker g, Apparaat a) {
        if (g == null) {
            throw new IllegalStateException("Er is niemand ingelogd");
        }
        if (g.isBeheerder()) {
            return true;
        }
        Woning eigen = g.getWoning();
        Woning vanApparaat = a.getWoning();
        return eigen != null && vanApparaat != null && eigen.getId() == vanApparaat.getId();
    }

    /** 7.5 wordt "7,5", 8.0 wordt "8,0", 7.25 wordt "7,25". */
    private static String kw(double waarde) {
        return new DecimalFormat("0.0##", DecimalFormatSymbols.getInstance(NL)).format(waarde);
    }

    // ---------------------------------------------------------------- gebouw en instellingen

    @Override
    public Gebouw getGebouw() {
        return gebouw;
    }

    @Override
    public void wijzigInstelling(Gebruiker door, String instelling, double nieuweWaarde) {
        controleerBeheerder(door);
        if (!Double.isFinite(nieuweWaarde) || nieuweWaarde <= 0) {
            throw new IllegalArgumentException("De waarde moet groter zijn dan 0");
        }
        if (instelling == null) {
            throw new IllegalArgumentException("Geen instelling opgegeven");
        }

        String oud;
        String nieuw;
        switch (instelling) {
            case "Limiet" -> {
                if (nieuweWaarde <= gebouw.getWeerAanOnderKw()) {
                    throw new IllegalArgumentException("De limiet moet hoger zijn dan 'weer aan onder'");
                }
                oud = kw(gebouw.getLimietKw());
                gebouw.setLimietKw(nieuweWaarde);
                nieuw = kw(nieuweWaarde);
            }
            case "Weer aan onder" -> {
                if (nieuweWaarde >= gebouw.getLimietKw()) {
                    throw new IllegalArgumentException("'Weer aan onder' moet lager zijn dan de limiet");
                }
                oud = kw(gebouw.getWeerAanOnderKw());
                gebouw.setWeerAanOnderKw(nieuweWaarde);
                nieuw = kw(nieuweWaarde);
            }
            case "Max. voorrang" -> {
                if (nieuweWaarde != Math.rint(nieuweWaarde) || nieuweWaarde > Integer.MAX_VALUE) {
                    throw new IllegalArgumentException("Max. voorrang moet in hele minuten");
                }
                oud = Integer.toString(gebouw.getMaxVoorrangsduurMin());
                gebouw.setMaxVoorrangsduurMin((int) nieuweWaarde);
                nieuw = Integer.toString((int) nieuweWaarde);
            }
            default -> throw new IllegalArgumentException("Onbekende instelling: " + instelling);
        }

        wijzigingen.add(new Instellingswijziging(volgendeWijzigingId++, LocalDateTime.now(), gebouw,
                door, instelling, oud, nieuw));
    }

    @Override
    public List<Instellingswijziging> getInstellingswijzigingen(Gebruiker door) {
        controleerBeheerder(door);
        return wijzigingen.stream()
                .sorted(Comparator.comparing(Instellingswijziging::getTijdstip).reversed())
                .toList();
    }

    // ---------------------------------------------------------------- gebruikers

    @Override
    public Gebruiker zoekGebruiker(String gebruikersnaam) {
        for (Gebruiker g : gebruikers) {
            if (g.getGebruikersnaam().equals(gebruikersnaam)) {
                return g;
            }
        }
        return null;
    }

    @Override
    public List<Gebruiker> getGebruikers(Gebruiker door) {
        controleerBeheerder(door);
        return List.copyOf(gebruikers);
    }

    // ---------------------------------------------------------------- apparaten

    @Override
    public List<Apparaat> getApparaten() {
        return List.copyOf(apparaten);
    }

    @Override
    public List<Apparaat> getApparatenVan(Gebruiker g) {
        return apparaten.stream()
                .filter(a -> magZien(g, a))
                .toList();
    }

    @Override
    public boolean isGepauzeerd(Apparaat a) {
        for (Afschakeling af : afschakelingen) {
            if (af.isOpen() && af.getApparaat().getId() == a.getId()) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- metingen

    @Override
    public Meting getLaatsteMeting() {
        if (metingen.isEmpty()) {
            return null;
        }
        return metingen.get(metingen.size() - 1);
    }

    @Override
    public List<Meting> getMetingen(LocalDateTime van, LocalDateTime tot) {
        return metingen.stream()
                .filter(m -> !m.getTijdstip().isBefore(van) && m.getTijdstip().isBefore(tot))
                .toList();
    }

    @Override
    public void voegMetingToe(double totaalKw, Bron bron) {
        // Nieuwe metingen zijn altijd de nieuwste, dus de lijst blijft van oud naar nieuw.
        metingen.add(new Meting(volgendeMetingId++, LocalDateTime.now(), totaalKw, bron));
    }

    // ---------------------------------------------------------------- pauzes

    @Override
    public List<Afschakeling> getAfschakelingen() {
        return afschakelingen.stream()
                .sorted(Comparator.comparing(Afschakeling::getStart).reversed())
                .toList();
    }

    @Override
    public List<Afschakeling> getAfschakelingenVan(Gebruiker g) {
        return afschakelingen.stream()
                .filter(af -> magZien(g, af.getApparaat()))
                .sorted(Comparator.comparing(Afschakeling::getStart).reversed())
                .toList();
    }

    @Override
    public Afschakeling startAfschakeling(Apparaat a, double gemetenKw) {
        if (isGepauzeerd(a)) {
            throw new IllegalStateException(a.getNaam() + " is al gepauzeerd");
        }
        Afschakeling af = new Afschakeling(volgendeAfschakelingId++, a, LocalDateTime.now(), null, null,
                gemetenKw, gebouw.getLimietKw());
        afschakelingen.add(af);
        return af;
    }

    @Override
    public void beeindigAfschakeling(Afschakeling af, EindReden reden) {
        af.beeindig(LocalDateTime.now(), reden);
    }
}
