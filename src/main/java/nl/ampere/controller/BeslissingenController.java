package nl.ampere.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/**
 * Controller voor beslissingen.fxml (Beslissingen, eigenaar: Naoufal).
 */
public class BeslissingenController {

    // onderdelen uit beslissingen.fxml (met dezelfde fx:id)
    @FXML
    private TextField datumVeld;

    @FXML
    private ComboBox<String> apparaatKeuze;

    @FXML
    private Label aantalLabel;

    @FXML
    private Label datumFout;

    @FXML
    private GridPane tabel;

    // de rij waar de volgende pauze komt; rij 0 is de kop
    private int rij = 1;

    // hoeveel pauzes er nu in de tabel staan
    private int aantal = 0;

    @FXML
    public void initialize() {
        apparaatKeuze.getItems().add("Alle apparaten");
        apparaatKeuze.getItems().add("Laadpunt 1");
        apparaatKeuze.getItems().add("Laadpunt 2");
        apparaatKeuze.setValue("Alle apparaten");

        toonPauzes();
    }

    // Wordt aangeroepen bij Enter in het datumveld of een andere keuze in de lijst.
    @FXML
    private void filterAangepast() {
        toonPauzes();
    }

    // Vult de tabel opnieuw met de pauzes die bij het filter passen.
    private void toonPauzes() {
        String datum = datumVeld.getText();

        if (!isGoedeDatum(datum)) {
            datumFout.setVisible(true);
            datumFout.setManaged(true);
            return;
        }
        datumFout.setVisible(false);
        datumFout.setManaged(false);

        leegTabel();
        rij = 1;
        aantal = 0;

        // Voorbeeldpauzes uit de mock-up (12 t/m 15 november), tot de NepData er is.
        // De nieuwste staat bovenaan.
        voegPauzeToe("15-11-2026", "Laadpunt 1", "17:46", "18:05", 8.1, 8.0, 19, "");
        voegPauzeToe("15-11-2026", "Laadpunt 2", "16:41", "Nog uit", 10.4, 8.0, 93, "");
        voegPauzeToe("13-11-2026", "Laadpunt 1", "17:58", "18:20", 8.2, 8.0, 22, "Voorrang");
        voegPauzeToe("12-11-2026", "Laadpunt 2", "17:20", "17:52", 8.2, 8.0, 32, "Verbinding weg");

        toonAantal();
    }

    // Past deze pauze bij de gekozen datum en het gekozen apparaat?
    private boolean pastBijFilter(String datum, String apparaat) {
        boolean goedeDatum = datum.equals(datumVeld.getText());

        String gekozen = apparaatKeuze.getValue();
        boolean goedApparaat = gekozen.equals("Alle apparaten") || apparaat.equals(gekozen);

        return goedeDatum && goedApparaat;
    }

    // Zet één pauze als nieuwe rij in de tabel, maar alleen als hij bij het filter past.
    private void voegPauzeToe(String datum, String apparaat, String uitOm, String weerAanOm,
                              double gemeten, double limiet, int duurInMinuten, String reden) {
        if (!pastBijFilter(datum, apparaat)) {
            return;
        }

        tabel.add(maakCel(apparaat), 0, rij);
        tabel.add(maakCel(uitOm), 1, rij);
        tabel.add(maakWeerAanCel(weerAanOm, reden), 2, rij);

        Label gemetenCel = maakCel(maakKw(gemeten));
        gemetenCel.getStyleClass().add("rechts");
        if (gemeten > limiet) {
            gemetenCel.getStyleClass().add("te-hoog");
        }
        tabel.add(gemetenCel, 3, rij);

        Label limietCel = maakCel(maakKw(limiet));
        limietCel.getStyleClass().add("rechts");
        tabel.add(limietCel, 4, rij);

        Label duurCel = maakCel(maakDuur(duurInMinuten));
        duurCel.getStyleClass().add("rechts");
        tabel.add(duurCel, 5, rij);

        rij = rij + 1;
        aantal = aantal + 1;
    }

    // Haalt alle rijen met pauzes weg, maar laat de kop (rij 0) staan.
    private void leegTabel() {
        int i = tabel.getChildren().size() - 1;
        while (i >= 0) {
            int rijVanCel = GridPane.getRowIndex(tabel.getChildren().get(i));
            if (rijVanCel > 0) {
                tabel.getChildren().remove(i);
            }
            i = i - 1;
        }
    }

    // "1 pauze" of bijvoorbeeld "2 pauzes"
    private void toonAantal() {
        if (aantal == 1) {
            aantalLabel.setText("1 pauze");
        } else {
            aantalLabel.setText(aantal + " pauzes");
        }
    }

    // De datum moet zo zijn: 15-11-2026 (dag-maand-jaar).
    private boolean isGoedeDatum(String datum) {
        if (datum.length() != 10) {
            return false;
        }
        if (datum.charAt(2) != '-' || datum.charAt(5) != '-') {
            return false;
        }

        // alle andere tekens moeten cijfers zijn
        int i = 0;
        while (i < datum.length()) {
            char teken = datum.charAt(i);
            if (i != 2 && i != 5) {
                if (teken < '0' || teken > '9') {
                    return false;
                }
            }
            i = i + 1;
        }

        int dag = Integer.parseInt(datum.substring(0, 2));
        int maand = Integer.parseInt(datum.substring(3, 5));
        return dag >= 1 && dag <= 31 && maand >= 1 && maand <= 12;
    }

    // Een gewone cel in de tabel.
    private Label maakCel(String tekst) {
        Label cel = new Label(tekst);
        cel.setMaxWidth(Double.MAX_VALUE);
        cel.getStyleClass().add("cel");
        return cel;
    }

    // De cel "Weer aan om": een tijd of het label "Nog uit", met eventueel een reden erachter.
    private HBox maakWeerAanCel(String weerAanOm, String reden) {
        HBox cel = new HBox(4);
        cel.setAlignment(Pos.CENTER_LEFT);
        cel.getStyleClass().add("cel");

        if (weerAanOm.equals("Nog uit")) {
            cel.getChildren().add(maakLabelMetVorm("Nog uit", "pil-nog-uit"));
        } else {
            cel.getChildren().add(new Label(weerAanOm));
        }

        if (reden.equals("Voorrang")) {
            cel.getChildren().add(maakLabelMetVorm("Voorrang", "pil-voorrang"));
        } else if (reden.equals("Verbinding weg")) {
            cel.getChildren().add(maakLabelMetVorm("Verbinding weg", "pil-verbinding"));
        }

        return cel;
    }

    // Een klein label met ronde hoeken, zoals "Nog uit".
    private Label maakLabelMetVorm(String tekst, String soort) {
        Label label = new Label(tekst);
        label.getStyleClass().add("pil");
        label.getStyleClass().add(soort);
        return label;
    }

    // 8.1 wordt "8,1 kW"
    private String maakKw(double kw) {
        String tekst = "" + kw;
        tekst = tekst.replace(".", ",");
        return tekst + " kW";
    }

    // 19 wordt "19 min", 60 wordt "1 u", 93 wordt "1 u 33 min"
    private String maakDuur(int duurInMinuten) {
        int uren = duurInMinuten / 60;
        int minuten = duurInMinuten % 60;

        if (uren == 0) {
            return minuten + " min";
        } else if (minuten == 0) {
            return uren + " u";
        } else {
            return uren + " u " + minuten + " min";
        }
    }
}
