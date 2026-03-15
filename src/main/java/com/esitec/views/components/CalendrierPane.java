package com.esitec.views.components;

import com.esitec.dao.SeanceDAO;
import com.esitec.models.Seance;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Composant Calendrier mensuel affichant les séances par jour.
 * Navigation mois par mois.
 */
public class CalendrierPane extends VBox {

    private SeanceDAO seanceDAO = new SeanceDAO();
    private YearMonth moisCourant = YearMonth.now();
    private int enseignantId; // 0 = tous
    private String classeFiltre; // null = toutes

    public CalendrierPane(int enseignantId, String classeFiltre) {
        this.enseignantId = enseignantId;
        this.classeFiltre = classeFiltre;
        setSpacing(10);
        setPadding(new Insets(15));
        construire();
    }

    public void construire() {
        getChildren().clear();

        // ===== NAVIGATION =====
        HBox nav = new HBox(15);
        nav.setAlignment(Pos.CENTER);

        Label btnPrev = new Label("◀");
        btnPrev.setFont(Font.font("Helvetica", FontWeight.BOLD, 18));
        btnPrev.setTextFill(Color.web("#003366"));
        btnPrev.setStyle("-fx-cursor: hand;");
        btnPrev.setOnMouseClicked(e -> { moisCourant = moisCourant.minusMonths(1); construire(); });

        Label lblMois = new Label(
            moisCourant.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH).toUpperCase()
            + " " + moisCourant.getYear());
        lblMois.setFont(Font.font("Helvetica", FontWeight.BOLD, 18));
        lblMois.setTextFill(Color.web("#003366"));

        Label btnNext = new Label("▶");
        btnNext.setFont(Font.font("Helvetica", FontWeight.BOLD, 18));
        btnNext.setTextFill(Color.web("#003366"));
        btnNext.setStyle("-fx-cursor: hand;");
        btnNext.setOnMouseClicked(e -> { moisCourant = moisCourant.plusMonths(1); construire(); });

        Label btnAuj = new Label("Aujourd'hui");
        btnAuj.setStyle("-fx-background-color: #003366; -fx-text-fill: white; " +
                "-fx-padding: 5 12 5 12; -fx-background-radius: 5; -fx-cursor: hand;");
        btnAuj.setOnMouseClicked(e -> { moisCourant = YearMonth.now(); construire(); });

        nav.getChildren().addAll(btnPrev, lblMois, btnNext, btnAuj);

        // ===== GRILLE CALENDRIER =====
        GridPane grille = new GridPane();
        grille.setHgap(4);
        grille.setVgap(4);

        String[] jours = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        for (int i = 0; i < jours.length; i++) {
            Label lbl = new Label(jours[i]);
            lbl.setFont(Font.font("Helvetica", FontWeight.BOLD, 12));
            lbl.setTextFill(Color.web("#003366"));
            lbl.setAlignment(Pos.CENTER);
            lbl.setMinWidth(100);
            lbl.setPadding(new Insets(5));
            lbl.setStyle("-fx-background-color: #e8eaf6; -fx-background-radius: 5;");
            grille.add(lbl, i, 0);
        }

        // Récupérer les séances du mois
        List<Seance> seances;
        if (enseignantId > 0) {
            seances = seanceDAO.getSeancesEnseignant(enseignantId);
        } else {
            seances = seanceDAO.getToutesSeances();
        }

        // Filtrer par classe si nécessaire
        if (classeFiltre != null && !classeFiltre.isEmpty()) {
            seances = seances.stream()
                .filter(s -> classeFiltre.equals(s.getClasseNom()))
                .collect(Collectors.toList());
        }

        // Grouper par date
        Map<LocalDate, List<Seance>> parDate = seances.stream()
            .filter(s -> YearMonth.from(s.getDate()).equals(moisCourant))
            .collect(Collectors.groupingBy(Seance::getDate));

        LocalDate premier = moisCourant.atDay(1);
        int decalage = premier.getDayOfWeek().getValue() - 1; // Lundi = 0
        int nbJours  = moisCourant.lengthOfMonth();
        LocalDate today = LocalDate.now();

        for (int jour = 1; jour <= nbJours; jour++) {
            LocalDate date = moisCourant.atDay(jour);
            int col = (decalage + jour - 1) % 7;
            int row = (decalage + jour - 1) / 7 + 1;

            VBox cellule = new VBox(2);
            cellule.setMinSize(100, 70);
            cellule.setMaxSize(100, 120);
            cellule.setPadding(new Insets(4));

            boolean estAujourdhui = date.equals(today);
            boolean estWeekend   = col >= 5;

            String bgColor = estAujourdhui ? "#bbdefb"
                           : estWeekend    ? "#fafafa"
                           : "white";

            cellule.setStyle(String.format(
                "-fx-background-color: %s; -fx-border-color: %s; -fx-border-radius: 6; " +
                "-fx-background-radius: 6; -fx-border-width: %s;",
                bgColor,
                estAujourdhui ? "#1565c0" : "#e0e0e0",
                estAujourdhui ? "2" : "1"
            ));

            Label lblJour = new Label(String.valueOf(jour));
            lblJour.setFont(Font.font("Helvetica", estAujourdhui ? FontWeight.BOLD : FontWeight.NORMAL, 12));
            lblJour.setTextFill(estWeekend ? Color.LIGHTGRAY : Color.web("#333333"));
            cellule.getChildren().add(lblJour);

            // Afficher les séances de ce jour
            List<Seance> seancesJour = parDate.getOrDefault(date, List.of());
            for (Seance s : seancesJour) {
                String couleur = switch (s.getStatut()) {
                    case "VALIDE"  -> "#2e7d32";
                    case "REJETE"  -> "#c62828";
                    default        -> "#e65100";
                };
                Label lblSeance = new Label("● " + s.getNomCours());
                lblSeance.setFont(Font.font("Helvetica", 9));
                lblSeance.setTextFill(Color.web(couleur));
                lblSeance.setWrapText(true);
                Tooltip tp = new Tooltip(s.getHeure() + " — " + s.getNomCours()
                    + " (" + s.getDuree() + "min)\n" + s.getContenu());
                Tooltip.install(lblSeance, tp);
                cellule.getChildren().add(lblSeance);
            }

            grille.add(cellule, col, row);
        }

        // Légende
        HBox legende = new HBox(20);
        legende.setAlignment(Pos.CENTER);
        legende.getChildren().addAll(
            legendeItem("● Validée",    "#2e7d32"),
            legendeItem("● En attente", "#e65100"),
            legendeItem("● Rejetée",    "#c62828"),
            legendeItem("■ Aujourd'hui","#1565c0")
        );

        ScrollPane scroll = new ScrollPane(grille);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");

        getChildren().addAll(nav, scroll, legende);
    }

    private HBox legendeItem(String texte, String couleur) {
        HBox item = new HBox(5);
        item.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(texte);
        lbl.setFont(Font.font("Helvetica", 11));
        lbl.setTextFill(Color.web(couleur));
        item.getChildren().add(lbl);
        return item;
    }
}
