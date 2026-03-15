package com.esitec.views;

import com.esitec.controllers.AuthController;
import com.esitec.models.Utilisateur;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LoginView {
    private Stage stage;
    private AuthController authController;

    // Particules animées
    private static class Particle {
        double x, y, vx, vy, size, opacity;
        String color;
        Particle(double w, double h, Random r) {
            x = r.nextDouble() * w;
            y = r.nextDouble() * h;
            vx = (r.nextDouble() - 0.5) * 0.6;
            vy = (r.nextDouble() - 0.5) * 0.6;
            size = 1.5 + r.nextDouble() * 3;
            opacity = 0.2 + r.nextDouble() * 0.5;
            String[] colors = {"#1a56db","#3b82f6","#60a5fa","#93c5fd","#ffffff"};
            color = colors[r.nextInt(colors.length)];
        }
        void update(double w, double h) {
            x += vx; y += vy;
            if (x < 0) x = w; if (x > w) x = 0;
            if (y < 0) y = h; if (y > h) y = 0;
        }
    }

    public LoginView(Stage stage) {
        this.stage = stage;
        this.authController = new AuthController();
    }

    public void afficher() {
        StackPane root = new StackPane();

        // ── CANVAS ANIMÉ (fond + particules) ───────────────────────
        Canvas canvas = new Canvas(1200, 750);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        List<Particle> particles = new ArrayList<>();
        Random rand = new Random();
        for (int i = 0; i < 120; i++) particles.add(new Particle(1200, 750, rand));

        // Animation des particules
        AnimationTimer timer = new AnimationTimer() {
            long lastTime = 0;
            double angle = 0;
            @Override public void handle(long now) {
                if (now - lastTime < 16_000_000) return;
                lastTime = now;
                angle += 0.003;
                double w = canvas.getWidth(), h = canvas.getHeight();

                // Fond dégradé animé
                LinearGradient bg = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#050d1a")),
                    new Stop(0.4, Color.web("#0a1628")),
                    new Stop(1, Color.web("#06122a"))
                );
                gc.setFill(bg); gc.fillRect(0, 0, w, h);

                // Cercles lumineux flottants
                double cx1 = w*0.2 + Math.sin(angle)*60, cy1 = h*0.3 + Math.cos(angle*0.7)*40;
                double cx2 = w*0.8 + Math.sin(angle*0.8)*80, cy2 = h*0.7 + Math.cos(angle)*50;
                RadialGradient glow1 = new RadialGradient(0,0,cx1,cy1,280,false,CycleMethod.NO_CYCLE,
                    new Stop(0,Color.web("#1a56db22")), new Stop(1,Color.TRANSPARENT));
                gc.setFill(glow1); gc.fillOval(cx1-280,cy1-280,560,560);
                RadialGradient glow2 = new RadialGradient(0,0,cx2,cy2,220,false,CycleMethod.NO_CYCLE,
                    new Stop(0,Color.web("#3b82f618")), new Stop(1,Color.TRANSPARENT));
                gc.setFill(glow2); gc.fillOval(cx2-220,cy2-220,440,440);

                // Grille de points
                gc.setFill(Color.web("rgba(255,255,255,0.04)"));
                for (int xi = 0; xi < w; xi += 50)
                    for (int yi = 0; yi < h; yi += 50)
                        gc.fillOval(xi-1, yi-1, 2, 2);

                // Lignes entre particules proches
                for (int i = 0; i < particles.size(); i++) {
                    Particle p1 = particles.get(i);
                    for (int j = i+1; j < particles.size(); j++) {
                        Particle p2 = particles.get(j);
                        double dx = p1.x-p2.x, dy = p1.y-p2.y;
                        double dist = Math.sqrt(dx*dx+dy*dy);
                        if (dist < 100) {
                            gc.setStroke(Color.web("rgba(100,181,246,"+(0.15*(1-dist/100))+")"));
                            gc.setLineWidth(0.5);
                            gc.strokeLine(p1.x, p1.y, p2.x, p2.y);
                        }
                    }
                }

                // Particules
                for (Particle p : particles) {
                    p.update(w, h);
                    gc.setFill(Color.web(p.color.replace(")", ","+p.opacity+")").replace("rgb(","rgba(").replace("#","")));
                    try {
                        int alpha = (int)(p.opacity * 255) & 0xFF;
                        String hex = String.format("%02x", alpha);
                        gc.setFill(Color.web(p.color + hex));
                    } catch(Exception ignored) { gc.setFill(Color.web("#3b82f6")); }
                    gc.fillOval(p.x - p.size/2, p.y - p.size/2, p.size, p.size);
                }
            }
        };
        timer.start();

        // ── PANNEAU GAUCHE : BRANDING ───────────────────────────────
        VBox left = new VBox(30);
        left.setPrefWidth(500);
        left.setAlignment(Pos.CENTER_LEFT);
        left.setPadding(new Insets(70, 60, 70, 80));
        left.setStyle("-fx-background-color: transparent;");

        // Badge
        Label badge = new Label("  ESITEC  ·  GROUPE SUP DE CO DAKAR  ");
        badge.setFont(Font.font("Monospace", FontWeight.BOLD, 10));
        badge.setTextFill(Color.web("#60a5fa"));
        badge.setStyle("-fx-background-color: rgba(59,130,246,0.1);"
            + "-fx-background-radius: 20; -fx-padding: 6 14;"
            + "-fx-border-color: rgba(59,130,246,0.3); -fx-border-radius: 20;");

        // Grand titre avec animation
        Label t1 = new Label("Cahier de");
        t1.setFont(Font.font("Georgia", FontWeight.BOLD, 56));
        t1.setTextFill(Color.WHITE);
        Label t2 = new Label("Texte");
        t2.setFont(Font.font("Georgia", FontWeight.BOLD, 56));
        t2.setTextFill(Color.web("#60a5fa"));
        Label t3 = new Label("Numérique");
        t3.setFont(Font.font("Georgia", FontWeight.BOLD, 56));
        t3.setTextFill(Color.WHITE);

        // Sous-titre
        Label sub = new Label("Plateforme officielle de suivi\npédagogique ESITEC");
        sub.setFont(Font.font("Georgia", FontPosture.ITALIC, 15));
        sub.setTextFill(Color.web("rgba(255,255,255,0.55)"));
        sub.setLineSpacing(5);

        // Stats en bas
        HBox stats = new HBox(30);
        stats.setAlignment(Pos.CENTER_LEFT);
        stats.getChildren().addAll(
            statBox("3", "Rôles"),
            separateur(),
            statBox("∞", "Séances"),
            separateur(),
            statBox("PDF", "Export")
        );

        // Animations d'entrée décalées
        animEntree(badge, 0);
        animEntree(t1, 100);
        animEntree(t2, 200);
        animEntree(t3, 300);
        animEntree(sub, 450);
        animEntree(stats, 600);

        left.getChildren().addAll(badge, t1, t2, t3, sub, stats);

        // ── PANNEAU DROIT : FORMULAIRE ──────────────────────────────
        VBox rightWrapper = new VBox();
        rightWrapper.setAlignment(Pos.CENTER);
        rightWrapper.setPadding(new Insets(40));
        HBox.setHgrow(rightWrapper, Priority.ALWAYS);

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(390);
        card.setMaxWidth(390);
        card.setPadding(new Insets(42, 42, 42, 42));
        card.setStyle(
            "-fx-background-color: rgba(255,255,255,0.04);"
            + "-fx-background-radius: 24;"
            + "-fx-border-color: rgba(255,255,255,0.1);"
            + "-fx-border-radius: 24;"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 50, 0, 0, 20);"
        );

        // Logo
        StackPane logoBox = new StackPane();
        logoBox.setPrefSize(70, 70);
        logoBox.setStyle("-fx-background-color: white; -fx-background-radius: 14;"
            + "-fx-effect: dropshadow(gaussian, rgba(26,86,219,0.4), 15, 0, 0, 4);");
        try {
            javafx.scene.image.Image logoImg = new javafx.scene.image.Image(
                getClass().getResourceAsStream("/logo.png"), 60, 60, true, true);
            javafx.scene.image.ImageView logoView = new javafx.scene.image.ImageView(logoImg);
            logoView.setFitWidth(60); logoView.setFitHeight(60);
            logoBox.getChildren().add(logoView);
        } catch (Exception ex) {
            Label logoLbl = new Label("S");
            logoLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 26));
            logoLbl.setTextFill(Color.web("#1a56db"));
            logoBox.getChildren().add(logoLbl);
        }

        Label cardTitre = new Label("Connexion");
        cardTitre.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        cardTitre.setTextFill(Color.WHITE);

        Label cardSub = new Label("Accédez à votre espace pédagogique");
        cardSub.setFont(Font.font("Georgia", FontPosture.ITALIC, 12));
        cardSub.setTextFill(Color.web("rgba(255,255,255,0.45)"));

        Separator sep2 = new Separator();
        sep2.setStyle("-fx-background-color: rgba(255,255,255,0.08);");

        // Champ email
        VBox emailBox = champGlass("EMAIL", "chef@esitec.sn");
        TextField tfEmail = (TextField) emailBox.getChildren().get(1);

        // Champ mdp
        VBox mdpBox = champGlassMdp("MOT DE PASSE");
        PasswordField pfMdp = (PasswordField)((HBox)mdpBox.getChildren().get(1)).getChildren().get(0);

        // Erreur
        Label lblErr = new Label();
        lblErr.setFont(Font.font("Helvetica", 12));
        lblErr.setTextFill(Color.web("#fca5a5"));
        lblErr.setVisible(false);
        lblErr.setWrapText(true);
        lblErr.setMaxWidth(306);
        lblErr.setStyle("-fx-background-color: rgba(220,38,38,0.15);"
            + "-fx-background-radius: 8; -fx-padding: 10 14;"
            + "-fx-border-color: rgba(220,38,38,0.3); -fx-border-radius: 8;");

        // Bouton connexion
        Button btnConn = new Button("Se connecter  →");
        btnConn.setMaxWidth(Double.MAX_VALUE);
        btnConn.setPrefHeight(48);
        btnConn.setFont(Font.font("Helvetica", FontWeight.BOLD, 14));
        btnConn.setStyle(
            "-fx-background-color: linear-gradient(to right, #1a56db, #3b82f6);"
            + "-fx-text-fill: white; -fx-background-radius: 12; -fx-cursor: hand;"
            + "-fx-effect: dropshadow(gaussian, rgba(26,86,219,0.5), 15, 0, 0, 5);"
        );
        btnConn.setOnMouseEntered(e -> {
            btnConn.setStyle("-fx-background-color: linear-gradient(to right, #1d4ed8, #60a5fa);"
                + "-fx-text-fill: white; -fx-background-radius: 12; -fx-cursor: hand;"
                + "-fx-effect: dropshadow(gaussian, rgba(96,165,250,0.7), 20, 0, 0, 6);");
            ScaleTransition sc = new ScaleTransition(Duration.millis(120), btnConn);
            sc.setToX(1.02); sc.setToY(1.02); sc.play();
        });
        btnConn.setOnMouseExited(e -> {
            btnConn.setStyle("-fx-background-color: linear-gradient(to right, #1a56db, #3b82f6);"
                + "-fx-text-fill: white; -fx-background-radius: 12; -fx-cursor: hand;"
                + "-fx-effect: dropshadow(gaussian, rgba(26,86,219,0.5), 15, 0, 0, 5);");
            ScaleTransition sc = new ScaleTransition(Duration.millis(120), btnConn);
            sc.setToX(1.0); sc.setToY(1.0); sc.play();
        });

        // Hint
        Label hint = new Label("Défaut : chef@esitec.sn  ·  admin123");
        hint.setFont(Font.font("Monospace", 10));
        hint.setTextFill(Color.web("rgba(255,255,255,0.2)"));
        hint.setMaxWidth(Double.MAX_VALUE);
        hint.setAlignment(Pos.CENTER);

        // Action
        Runnable action = () -> {
            String email = tfEmail.getText().trim();
            String mdp = pfMdp.getText();
            lblErr.setVisible(false);
            if (email.isEmpty() || mdp.isEmpty()) {
                lblErr.setText("Veuillez remplir tous les champs.");
                lblErr.setVisible(true);
                return;
            }
            // Animation de chargement
            btnConn.setText("Connexion en cours...");
            btnConn.setDisable(true);
            PauseTransition pause = new PauseTransition(Duration.millis(600));
            pause.setOnFinished(ev -> {
                Utilisateur u = authController.seConnecter(email, mdp);
                btnConn.setText("Se connecter  →");
                btnConn.setDisable(false);
                if (u != null) {
                    timer.stop();
                    switch (u.getRole()) {
                        case Utilisateur.ROLE_CHEF        -> new DashboardChefView(stage, u).afficher();
                        case Utilisateur.ROLE_ENSEIGNANT  -> new DashboardEnseignantView(stage, u).afficher();
                        case Utilisateur.ROLE_RESPONSABLE -> new DashboardResponsableView(stage, u).afficher();
                    }
                } else {
                    lblErr.setText("Email ou mot de passe incorrect.");
                    lblErr.setVisible(true);
                    pfMdp.clear();
                    // Shake
                    Timeline shake = new Timeline(
                        new KeyFrame(Duration.millis(0),   new KeyValue(card.translateXProperty(), 0)),
                        new KeyFrame(Duration.millis(60),  new KeyValue(card.translateXProperty(), -10)),
                        new KeyFrame(Duration.millis(120), new KeyValue(card.translateXProperty(), 10)),
                        new KeyFrame(Duration.millis(180), new KeyValue(card.translateXProperty(), -7)),
                        new KeyFrame(Duration.millis(240), new KeyValue(card.translateXProperty(), 7)),
                        new KeyFrame(Duration.millis(300), new KeyValue(card.translateXProperty(), 0))
                    );
                    shake.play();
                }
            });
            pause.play();
        };
        btnConn.setOnAction(e -> action.run());
        pfMdp.setOnAction(e -> action.run());

        // Animation entrée card
        card.setTranslateY(25); card.setOpacity(0);
        Timeline entreeCard = new Timeline(new KeyFrame(Duration.millis(800),
            new KeyValue(card.translateYProperty(), 0, Interpolator.SPLINE(0.22, 1, 0.36, 1)),
            new KeyValue(card.opacityProperty(), 1, Interpolator.EASE_OUT)
        ));
        entreeCard.setDelay(Duration.millis(400));
        entreeCard.play();

        card.getChildren().addAll(logoBox, cardTitre, cardSub, sep2, emailBox, mdpBox, lblErr, btnConn, hint);
        rightWrapper.getChildren().add(card);

        // Layout principal
        HBox main = new HBox();
        main.setAlignment(Pos.CENTER);
        main.getChildren().addAll(left, rightWrapper);

        root.getChildren().addAll(canvas, main);

        // Redimensionner le canvas avec la fenêtre
        Scene scene = new Scene(root, 1200, 750);
        scene.widthProperty().addListener((o,ov,nv) -> canvas.setWidth(nv.doubleValue()));
        scene.heightProperty().addListener((o,ov,nv) -> canvas.setHeight(nv.doubleValue()));

        stage.setTitle("Cahier de Texte Numérique — ESITEC");
        stage.setScene(scene);
        stage.setMinWidth(900); stage.setMinHeight(600);
        stage.show();
        tfEmail.requestFocus();
    }

    private void animEntree(javafx.scene.Node node, int delayMs) {
        node.setTranslateX(-30); node.setOpacity(0);
        Timeline tl = new Timeline(new KeyFrame(Duration.millis(600),
            new KeyValue(node.translateXProperty(), 0, Interpolator.SPLINE(0.22,1,0.36,1)),
            new KeyValue(node.opacityProperty(), 1, Interpolator.EASE_OUT)
        ));
        tl.setDelay(Duration.millis(delayMs));
        tl.play();
    }

    private VBox champGlass(String label, String placeholder) {
        VBox box = new VBox(6);
        Label lbl = new Label(label);
        lbl.setFont(Font.font("Monospace", FontWeight.BOLD, 9));
        lbl.setTextFill(Color.web("#60a5fa"));
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        String base = "-fx-background-color: rgba(255,255,255,0.06);"
            + "-fx-border-radius: 10; -fx-background-radius: 10;"
            + "-fx-padding: 12 14; -fx-font-size: 13; -fx-text-fill: white;"
            + "-fx-prompt-text-fill: rgba(255,255,255,0.25);";
        tf.setStyle(base + "-fx-border-color: rgba(255,255,255,0.1);");
        tf.focusedProperty().addListener((o,ov,nv) ->
            tf.setStyle(base + "-fx-border-color: " + (nv ? "#3b82f6" : "rgba(255,255,255,0.1)") + ";"));
        box.getChildren().addAll(lbl, tf);
        return box;
    }

    private VBox champGlassMdp(String label) {
        VBox box = new VBox(6);
        Label lbl = new Label(label);
        lbl.setFont(Font.font("Monospace", FontWeight.BOLD, 9));
        lbl.setTextFill(Color.web("#60a5fa"));
        HBox row = new HBox();
        String baseRow = "-fx-background-color: rgba(255,255,255,0.06);"
            + "-fx-border-radius: 10; -fx-background-radius: 10;"
            + "-fx-border-color: rgba(255,255,255,0.1);";
        row.setStyle(baseRow);
        PasswordField pf = new PasswordField();
        pf.setPromptText("••••••••");
        pf.setStyle("-fx-background-color: transparent; -fx-border-width: 0;"
            + "-fx-padding: 12 14; -fx-font-size: 13; -fx-text-fill: white;"
            + "-fx-prompt-text-fill: rgba(255,255,255,0.25);");
        HBox.setHgrow(pf, Priority.ALWAYS);
        pf.focusedProperty().addListener((o,ov,nv) ->
            row.setStyle(baseRow.replace("rgba(255,255,255,0.1)", nv ? "#3b82f6" : "rgba(255,255,255,0.1)")));
        row.getChildren().add(pf);
        box.getChildren().addAll(lbl, row);
        return box;
    }

    private VBox statBox(String val, String label) {
        VBox b = new VBox(3);
        b.setAlignment(Pos.CENTER_LEFT);
        Label lv = new Label(val);
        lv.setFont(Font.font("Georgia", FontWeight.BOLD, 26));
        lv.setTextFill(Color.web("#60a5fa"));
        Label ll = new Label(label);
        ll.setFont(Font.font("Helvetica", 11));
        ll.setTextFill(Color.web("rgba(255,255,255,0.45)"));
        b.getChildren().addAll(lv, ll);
        return b;
    }

    private Label separateur() {
        Label l = new Label("|");
        l.setTextFill(Color.web("rgba(255,255,255,0.15)"));
        l.setFont(Font.font(20));
        l.setPadding(new Insets(0, 0, 8, 0));
        return l;
    }
}
