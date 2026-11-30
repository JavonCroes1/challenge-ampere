package nl.ampere.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/**
 * Controller voor beslissingen.fxml (Beslissingen, eigenaar: Naoufal).
 */
public class BeslissingenController {

    // de tabel uit beslissingen.fxml (fx:id="tabel")
    @FXML
    private GridPane tabel;

    // de rij waar de volgende pauze komt; rij 0 is de kop
    private int rij = 1;

    @FXML
    public void initialize() {
        toonPauzes();
    }

    // Voorbeeldpauzes uit de mock-up (15-11-2026), tot de NepData er is.
    private void toonPauzes() {
        voegPauzeToe("Laadpunt 1", "17:46", "18:05", 8.1, 8.0, 19, "");
        voegPauzeToe("Laadpunt 2", "16:41", "Nog uit", 10.4, 8.0, 93, "");
    }

    // Zet één pauze als nieuwe rij in de tabel.
    private void voegPauzeToe(String apparaat, String uitOm, String weerAanOm,
                              double gemeten, double limiet, int duurInMinuten, String reden) {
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
