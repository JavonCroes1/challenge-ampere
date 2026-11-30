package nl.ampere.data;

import nl.ampere.model.Afschakeling;
import nl.ampere.model.Apparaat;
import nl.ampere.model.EindReden;
import nl.ampere.model.Gebruiker;
import nl.ampere.model.Meting;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests voor NepData. Elke test maakt een eigen NepData, omdat sommige tests data aanpassen
 * (in een scherm altijd Data.get() gebruiken).
 */
class NepDataTest {

    private NepData data;
    private Gebruiker thijs;
    private Gebruiker jan;

    @BeforeEach
    void maakData() {
        data = new NepData();
        thijs = data.zoekGebruiker("thijs");
        jan = data.zoekGebruiker("jan");
    }

    private Apparaat apparaat(String naam) {
        return data.getApparaten().stream()
                .filter(a -> a.getNaam().equals(naam))
                .findFirst()
                .orElseThrow();
    }

    // ---- apparaten en privacy (risico 1) ----

    @Test
    void erZijnDrieApparaten() {
        assertEquals(3, data.getApparaten().size());
    }

    @Test
    void bewonerZietAlleenApparatenVanEigenWoning() {
        List<Apparaat> vanJan = data.getApparatenVan(jan);
        assertEquals(1, vanJan.size());
        assertEquals("Laadpunt 1", vanJan.get(0).getNaam());

        assertEquals(3, data.getApparatenVan(thijs).size());
    }

    @Test
    void bewonerZietGeenPauzesVanDeBuren() {
        List<Afschakeling> vanJan = data.getAfschakelingenVan(jan);
        assertFalse(vanJan.isEmpty());
        for (Afschakeling af : vanJan) {
            assertEquals("Laadpunt 1", af.getApparaat().getNaam());
        }
    }

    @Test
    void laadpunt2IsGepauzeerdEnLaadpunt1Niet() {
        assertTrue(data.isGepauzeerd(apparaat("Laadpunt 2")));
        assertFalse(data.isGepauzeerd(apparaat("Laadpunt 1")));
    }

    // ---- metingen en tijd ----

    @Test
    void laatsteMetingIs6Komma9EnNietInDeToekomst() {
        Meting laatste = data.getLaatsteMeting();
        assertEquals(6.9, laatste.getTotaalKw());
        assertFalse(laatste.getTijdstip().isAfter(LocalDateTime.now()));
    }

    @Test
    void geenMetingOfPauzeInDeToekomst() {
        LocalDateTime nu = LocalDateTime.now();
        List<Meting> alleMetingen = data.getMetingen(LocalDateTime.MIN, LocalDateTime.MAX);
        assertEquals(14, alleMetingen.size());
        for (Meting m : alleMetingen) {
            assertFalse(m.getTijdstip().isAfter(nu));
        }
        for (Afschakeling af : data.getAfschakelingen()) {
            assertFalse(af.getStart().isAfter(nu));
        }
    }

    @Test
    void openPauzeVanLaadpunt2DuurtMinstens93Minuten() {
        Afschakeling open = data.getAfschakelingen().stream()
                .filter(Afschakeling::isOpen)
                .findFirst()
                .orElseThrow();
        assertEquals("Laadpunt 2", open.getApparaat().getNaam());
        assertTrue(open.getDuur().toMinutes() >= 93);
    }

    // ---- instellingen en rechten (risico 3) ----

    @Test
    void beheerderWijzigtLimiet() {
        int voor = data.getInstellingswijzigingen(thijs).size();

        data.wijzigInstelling(thijs, "Limiet", 9.0);

        assertEquals(9.0, data.getGebouw().getLimietKw());
        assertEquals(voor + 1, data.getInstellingswijzigingen(thijs).size());
        assertEquals("9,0", data.getInstellingswijzigingen(thijs).get(0).getNieuweWaarde());
    }

    @Test
    void bewonerMagGeenInstellingWijzigen() {
        assertThrows(IllegalStateException.class, () -> data.wijzigInstelling(jan, "Limiet", 9.0));
        assertEquals(8.0, data.getGebouw().getLimietKw());
    }

    @Test
    void bewonerMagGeenGebruikersOfWijzigingenZien() {
        assertThrows(IllegalStateException.class, () -> data.getGebruikers(jan));
        assertThrows(IllegalStateException.class, () -> data.getInstellingswijzigingen(jan));
    }

    @Test
    void weerAanOnderBovenLimietWordtGeweigerd() {
        assertThrows(IllegalArgumentException.class, () -> data.wijzigInstelling(thijs, "Weer aan onder", 9.5));
        assertEquals(7.0, data.getGebouw().getWeerAanOnderKw());
    }

    @Test
    void limietOnderWeerAanOnderWordtGeweigerd() {
        assertThrows(IllegalArgumentException.class, () -> data.wijzigInstelling(thijs, "Limiet", 6.0));
        assertEquals(8.0, data.getGebouw().getLimietKw());
    }

    @Test
    void ongeldigeWaardenWordenGeweigerd() {
        assertThrows(IllegalArgumentException.class, () -> data.wijzigInstelling(thijs, "Max. voorrang", 0));
        assertThrows(IllegalArgumentException.class, () -> data.wijzigInstelling(thijs, "Max. voorrang", 90.5));
        assertEquals(240, data.getGebouw().getMaxVoorrangsduurMin());
    }

    // ---- pauzes starten en beëindigen (scheduler) ----

    @Test
    void pauzeStartenEnBeeindigen() {
        Apparaat laadpunt1 = apparaat("Laadpunt 1");

        Afschakeling af = data.startAfschakeling(laadpunt1, 8.3);
        assertTrue(data.isGepauzeerd(laadpunt1));
        assertEquals(8.0, af.getLimietKw());

        data.beeindigAfschakeling(af, EindReden.AUTOMATISCH);
        assertFalse(data.isGepauzeerd(laadpunt1));
        assertEquals(EindReden.AUTOMATISCH, af.getEindReden());
    }
}
