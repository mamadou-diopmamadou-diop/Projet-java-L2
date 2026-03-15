package com.esitec.views.components;

import com.esitec.dao.CoursDAO;
import com.esitec.dao.SeanceDAO;
import com.esitec.dao.UtilisateurDAO;
import com.esitec.models.Cours;
import com.esitec.models.Seance;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.util.Duration;
import javafx.beans.property.SimpleDoubleProperty;
import java.util.*;
import java.util.stream.Collectors;

public class StatistiquesPane extends VBox {

    private static final String BG    = "#111111";
    private static final String CARD  = "#1a1a1a";
    private static final String BORDER= "#2a2a2a";
    private static final String TEXT  = "#f1f1f1";
    private static final String TEXT2 = "#9ca3af";
    private static final String BLUE  = "#3b82f6";
    private static final String GREEN = "#22c55e";
    private static final String ORANGE= "#f59e0b";
    private static final String RED   = "#ef4444";
    private static final String PURPLE= "#a855f7";

    private SeanceDAO seanceDAO = new SeanceDAO();
    private CoursDAO  coursDAO  = new CoursDAO();
    private UtilisateurDAO userDAO = new UtilisateurDAO();

    public StatistiquesPane() {
        super(24);
        setPadding(new Insets(28));
        setStyle("-fx-background-color:" + BG + ";");

        Label titre = new Label("📊  Statistiques & Analyses");
        titre.setFont(Font.font("Helvetica", FontWeight.BOLD, 22));
        titre.setTextFill(javafx.scene.paint.Color.web(TEXT));

        Label sousTitre = new Label("Vue complète de l'activité pédagogique");
        sousTitre.setFont(Font.font("Helvetica", 13));
        sousTitre.setTextFill(javafx.scene.paint.Color.web(TEXT2));

        getChildren().addAll(titre, sousTitre);

        List<Seance> seances = seanceDAO.getToutesSeances();
        List<Cours>  cours   = coursDAO.getTous();

        long nbVal = seances.stream().filter(s -> "VALIDE".equals(s.getStatut())).count();
        long nbAtt = seances.stream().filter(s -> "EN_ATTENTE".equals(s.getStatut())).count();
        long nbRej = seances.stream().filter(s -> "REJETE".equals(s.getStatut())).count();
        long total = seances.size();

        // Ligne 1 : Donut + Barres statuts
        HBox ligne1 = new HBox(20);
        ligne1.getChildren().addAll(
            creerDonut(nbVal, nbAtt, nbRej, total),
            creerBarresStatuts(seances, cours)
        );

        // Ligne 2 : Progression cours + Activité hebdo
        HBox ligne2 = new HBox(20);
        ligne2.getChildren().addAll(
            creerProgressionCours(seances, cours),
            creerActiviteHebdo(seances)
        );

        // Ligne 3 : Répartition par enseignant
        getChildren().addAll(ligne1, ligne2, creerRepartitionEnseignants(seances, cours));
    }

    // ── DONUT ANIMÉ ──────────────────────────────────────────────────
    private VBox creerDonut(long nbVal, long nbAtt, long nbRej, long total) {
        VBox card = card("Répartition des séances");
        card.setPrefWidth(320);

        Canvas canvas = new Canvas(260, 220);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        double cx = 130, cy = 110, r = 80, ri = 48;

        // Animation du donut
        SimpleDoubleProperty progress = new SimpleDoubleProperty(0);
        Timeline tl = new Timeline(
            new KeyFrame(Duration.millis(1200),
                new KeyValue(progress, 1.0, Interpolator.EASE_OUT))
        );

        progress.addListener((o, ov, nv) -> {
            gc.clearRect(0, 0, 260, 220);
            double p = nv.doubleValue();
            double tot = total > 0 ? total : 1;
            double[] vals = {nbVal, nbAtt, nbRej};
            String[] cols = {GREEN, ORANGE, RED};
            double startAngle = -90;

            for (int i = 0; i < vals.length; i++) {
                double sweep = (vals[i] / tot) * 360 * p;
                gc.setFill(javafx.scene.paint.Color.web(cols[i]));
                gc.fillArc(cx - r, cy - r, r * 2, r * 2, startAngle, -sweep, javafx.scene.shape.ArcType.ROUND);
                startAngle -= sweep;
            }
            // Trou central
            gc.setFill(javafx.scene.paint.Color.web(CARD));
            gc.fillOval(cx - ri, cy - ri, ri * 2, ri * 2);
            // Texte central
            gc.setFill(javafx.scene.paint.Color.WHITE);
            gc.setFont(Font.font("Helvetica", FontWeight.BOLD, 22));
            gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
            gc.fillText(String.valueOf((long)(total * p)), cx, cy + 5);
            gc.setFont(Font.font("Helvetica", 10));
            gc.setFill(javafx.scene.paint.Color.web(TEXT2));
            gc.fillText("séances", cx, cy + 20);
        });
        tl.play();

        // Légende
        VBox legend = new VBox(8);
        String[][] items = {
            {GREEN,  "Validées",   String.valueOf(nbVal)},
            {ORANGE, "En attente", String.valueOf(nbAtt)},
            {RED,    "Rejetées",   String.valueOf(nbRej)},
        };
        for (String[] it : items) {
            HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
            javafx.scene.shape.Rectangle dot = new javafx.scene.shape.Rectangle(10, 10);
            dot.setFill(javafx.scene.paint.Color.web(it[0]));
            dot.setArcWidth(3); dot.setArcHeight(3);
            Label ll = new Label(it[1]);
            ll.setTextFill(javafx.scene.paint.Color.web(TEXT2));
            ll.setFont(Font.font("Helvetica", 12));
            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
            Label lv = new Label(it[2]);
            lv.setTextFill(javafx.scene.paint.Color.web(it[0]));
            lv.setFont(Font.font("Helvetica", FontWeight.BOLD, 12));
            row.getChildren().addAll(dot, ll, sp, lv);
            legend.getChildren().add(row);
        }

        card.getChildren().addAll(canvas, legend);
        return card;
    }

    // ── BARRES PAR CLASSE ────────────────────────────────────────────
    private VBox creerBarresStatuts(List<Seance> seances, List<Cours> cours) {
        VBox card = card("Séances par classe");
        HBox.setHgrow(card, Priority.ALWAYS);

        Map<String, Long> parClasse = seances.stream()
            .collect(Collectors.groupingBy(Seance::getClasseNom, Collectors.counting()));

        if (parClasse.isEmpty()) {
            Label lv = new Label("Aucune donnée disponible.");
            lv.setTextFill(javafx.scene.paint.Color.web(TEXT2));
            card.getChildren().add(lv);
            return card;
        }

        long max = parClasse.values().stream().mapToLong(Long::longValue).max().orElse(1);
        String[] palette = {BLUE, GREEN, ORANGE, PURPLE, RED};
        int ci = 0;

        for (Map.Entry<String, Long> entry : parClasse.entrySet()) {
            String color = palette[ci++ % palette.length];
            double pct = (double) entry.getValue() / max;

            HBox row = new HBox(12); row.setAlignment(Pos.CENTER_LEFT);
            Label lbl = new Label(entry.getKey());
            lbl.setMinWidth(90); lbl.setFont(Font.font("Helvetica", FontWeight.BOLD, 11));
            lbl.setTextFill(javafx.scene.paint.Color.web(TEXT));

            StackPane track = new StackPane();
            track.setPrefHeight(22);
            track.setStyle("-fx-background-color: #2a2a2a; -fx-background-radius: 6;");
            HBox.setHgrow(track, Priority.ALWAYS);

            Pane fill = new Pane();
            fill.setPrefHeight(22);
            fill.setPrefWidth(0);
            fill.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 6;");
            StackPane.setAlignment(fill, Pos.CENTER_LEFT);
            track.getChildren().add(fill);

            // Texte sur la barre
            Label lv2 = new Label(entry.getValue() + " séances");
            lv2.setFont(Font.font("Helvetica", FontWeight.BOLD, 10));
            lv2.setTextFill(javafx.scene.paint.Color.WHITE);
            lv2.setStyle("-fx-padding: 0 8;");
            StackPane.setAlignment(lv2, Pos.CENTER_LEFT);
            track.getChildren().add(lv2);

            row.getChildren().addAll(lbl, track);
            card.getChildren().add(row);

            // Animation barre
            double targetWidth = pct * 350;
            Timeline tl = new Timeline(new KeyFrame(Duration.millis(900),
                new KeyValue(fill.prefWidthProperty(), targetWidth, Interpolator.EASE_OUT)));
            tl.setDelay(Duration.millis(ci * 100));
            tl.play();
        }
        return card;
    }

    // ── PROGRESSION COURS ────────────────────────────────────────────
    private VBox creerProgressionCours(List<Seance> seances, List<Cours> cours) {
        VBox card = card("Progression des cours (heures)");
        HBox.setHgrow(card, Priority.ALWAYS);

        if (cours.isEmpty()) {
            Label lv = new Label("Aucun cours assigné.");
            lv.setTextFill(javafx.scene.paint.Color.web(TEXT2));
            card.getChildren().add(lv); return card;
        }

        int ci = 0;
        String[] palette = {BLUE, GREEN, ORANGE, PURPLE, RED};
        for (Cours c : cours) {
            int minVal = seances.stream()
                .filter(s -> s.getCoursId() == c.getId() && "VALIDE".equals(s.getStatut()))
                .mapToInt(Seance::getDuree).sum();
            double hFaites = minVal / 60.0;
            double pct = c.getVolumeHoraire() > 0 ? Math.min(1.0, hFaites / c.getVolumeHoraire()) : 0;
            String col = pct >= 1.0 ? GREEN : pct >= 0.6 ? BLUE : pct >= 0.3 ? ORANGE : RED;

            VBox rowBox = new VBox(4);
            HBox header = new HBox(8); header.setAlignment(Pos.CENTER_LEFT);
            Label nm = new Label(c.getMatiere() + "  ·  " + c.getClasse());
            nm.setFont(Font.font("Helvetica", FontWeight.BOLD, 11)); nm.setTextFill(javafx.scene.paint.Color.web(TEXT));
            HBox.setHgrow(nm, Priority.ALWAYS);
            Label pctLbl = new Label((int)(pct*100) + "%");
            pctLbl.setFont(Font.font("Helvetica", FontWeight.BOLD, 11)); pctLbl.setTextFill(javafx.scene.paint.Color.web(col));
            Label hLbl = new Label(String.format("%.1fh / %dh", hFaites, c.getVolumeHoraire()));
            hLbl.setFont(Font.font("Helvetica", 10)); hLbl.setTextFill(javafx.scene.paint.Color.web(TEXT2));
            header.getChildren().addAll(nm, pctLbl, hLbl);

            StackPane track = new StackPane(); track.setPrefHeight(8);
            track.setStyle("-fx-background-color: #2a2a2a; -fx-background-radius: 4;");
            Pane fill = new Pane(); fill.setPrefHeight(8); fill.setPrefWidth(0);
            fill.setStyle("-fx-background-color:" + col + "; -fx-background-radius: 4;");
            StackPane.setAlignment(fill, Pos.CENTER_LEFT); track.getChildren().add(fill);

            rowBox.getChildren().addAll(header, track);
            card.getChildren().add(rowBox);

            double tw = pct * 500;
            Timeline tl = new Timeline(new KeyFrame(Duration.millis(1000),
                new KeyValue(fill.prefWidthProperty(), tw, Interpolator.EASE_OUT)));
            tl.setDelay(Duration.millis(ci++ * 120));
            tl.play();
        }
        return card;
    }

    // ── ACTIVITÉ HEBDOMADAIRE ─────────────────────────────────────────
    private VBox creerActiviteHebdo(List<Seance> seances) {
        VBox card = card("Activité des 7 derniers jours");
        card.setPrefWidth(300);

        Canvas canvas = new Canvas(280, 160);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Compter séances par jour (simulation sur les données existantes)
        String[] jours = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        int[] counts = new int[7];
        seances.forEach(s -> {
            if (s.getDate() != null) {
                int dow = s.getDate().getDayOfWeek().getValue() - 1;
                if (dow >= 0 && dow < 7) counts[dow]++;
            }
        });
        int maxC = Arrays.stream(counts).max().orElse(1);
        if (maxC == 0) maxC = 1;

        // Animation
        SimpleDoubleProperty prog = new SimpleDoubleProperty(0);
        int[] finalMaxC = {maxC};
        Timeline tl = new Timeline(new KeyFrame(Duration.millis(1000),
            new KeyValue(prog, 1.0, Interpolator.EASE_OUT)));
        prog.addListener((o, ov, nv) -> {
            gc.clearRect(0, 0, 280, 160);
            double p = nv.doubleValue();
            double barW = 26, gap = 14, startX = 18;
            double maxH = 110;

            // Lignes de grille
            gc.setStroke(javafx.scene.paint.Color.web("#2a2a2a"));
            gc.setLineWidth(0.5);
            for (int i = 0; i <= 4; i++) {
                double y = 10 + (maxH / 4) * i;
                gc.strokeLine(10, y, 270, y);
            }

            for (int i = 0; i < 7; i++) {
                double x = startX + i * (barW + gap);
                double h = (counts[i] / (double) finalMaxC[0]) * maxH * p;
                // Dégradé barre
                LinearGradient grad = new LinearGradient(x, 120-h, x, 120, false, CycleMethod.NO_CYCLE,
                    new Stop(0, javafx.scene.paint.Color.web(BLUE)),
                    new Stop(1, javafx.scene.paint.Color.web("#1e3a8a")));
                gc.setFill(grad);
                gc.fillRoundRect(x, 120 - h, barW, h, 6, 6);
                // Valeur
                if (counts[i] > 0 && p > 0.8) {
                    gc.setFill(javafx.scene.paint.Color.WHITE);
                    gc.setFont(Font.font("Helvetica", FontWeight.BOLD, 9));
                    gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
                    gc.fillText(String.valueOf(counts[i]), x + barW/2, 120 - h - 5);
                }
                // Jour
                gc.setFill(javafx.scene.paint.Color.web(TEXT2));
                gc.setFont(Font.font("Helvetica", 9));
                gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
                gc.fillText(jours[i], x + barW/2, 140);
            }
        });
        tl.play();

        card.getChildren().add(canvas);
        return card;
    }

    // ── RÉPARTITION PAR ENSEIGNANT ────────────────────────────────────
    private VBox creerRepartitionEnseignants(List<Seance> seances, List<Cours> cours) {
        VBox card = card("Répartition par enseignant");

        if (cours.isEmpty()) {
            Label lv = new Label("Aucun enseignant assigné.");
            lv.setTextFill(javafx.scene.paint.Color.web(TEXT2));
            card.getChildren().add(lv); return card;
        }

        // Regrouper par enseignant
        Map<String, long[]> parEns = new LinkedHashMap<>();
        cours.forEach(c -> {
            String nom = c.getNomEnseignant();
            if (!parEns.containsKey(nom)) parEns.put(nom, new long[]{0,0,0});
            seances.stream().filter(s -> s.getCoursId() == c.getId()).forEach(s -> {
                if ("VALIDE".equals(s.getStatut())) parEns.get(nom)[0]++;
                else if ("EN_ATTENTE".equals(s.getStatut())) parEns.get(nom)[1]++;
                else parEns.get(nom)[2]++;
            });
        });

        GridPane grid = new GridPane();
        grid.setHgap(16); grid.setVgap(12);

        // En-têtes
        String[] headers = {"Enseignant", "Validées", "En attente", "Rejetées", "Total", "Taux"};
        String[] hcols = {TEXT2, GREEN, ORANGE, RED, TEXT2, BLUE};
        for (int i = 0; i < headers.length; i++) {
            Label h = new Label(headers[i]);
            h.setFont(Font.font("Helvetica", FontWeight.BOLD, 11));
            h.setTextFill(javafx.scene.paint.Color.web(hcols[i]));
            h.setMinWidth(i == 0 ? 160 : 80);
            grid.add(h, i, 0);
        }

        // Séparateur
        javafx.scene.control.Separator sep = new javafx.scene.control.Separator();
        sep.setStyle("-fx-background-color:" + BORDER + ";");

        int row = 1;
        for (Map.Entry<String, long[]> e : parEns.entrySet()) {
            long[] v = e.getValue();
            long tot = v[0] + v[1] + v[2];
            double taux = tot > 0 ? (v[0] * 100.0 / tot) : 0;

            Label[] cells = {
                styled(e.getKey(), TEXT, true),
                styled(String.valueOf(v[0]), GREEN, false),
                styled(String.valueOf(v[1]), ORANGE, false),
                styled(String.valueOf(v[2]), RED, false),
                styled(String.valueOf(tot), TEXT, false),
                styled(String.format("%.0f%%", taux), taux >= 70 ? GREEN : taux >= 40 ? ORANGE : RED, true),
            };
            for (int i = 0; i < cells.length; i++) {
                cells[i].setMinWidth(i == 0 ? 160 : 80);
                grid.add(cells[i], i, row);
            }
            row++;
        }

        card.getChildren().addAll(sep, grid);
        return card;
    }

    private Label styled(String text, String color, boolean bold) {
        Label l = new Label(text);
        l.setFont(Font.font("Helvetica", bold ? FontWeight.BOLD : FontWeight.NORMAL, 12));
        l.setTextFill(javafx.scene.paint.Color.web(color));
        return l;
    }

    private VBox card(String titre) {
        VBox c = new VBox(12);
        c.setPadding(new Insets(20, 22, 20, 22));
        c.setStyle("-fx-background-color:" + CARD + "; -fx-background-radius:14;"
            + "-fx-border-color:" + BORDER + "; -fx-border-radius:14; -fx-border-width:1;");
        Label l = new Label(titre);
        l.setFont(Font.font("Helvetica", FontWeight.BOLD, 13));
        l.setTextFill(javafx.scene.paint.Color.web(TEXT));
        c.getChildren().add(l);
        return c;
    }
}
