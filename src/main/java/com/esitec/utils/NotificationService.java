package com.esitec.utils;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Service de notifications toast — affiche des messages en bas à droite de l'écran.
 */
public class NotificationService {

    public enum Type { SUCCES, ERREUR, INFO, AVERTISSEMENT }

    private static final List<Popup> popupsActifs = new ArrayList<>();

    /**
     * Affiche une notification toast.
     */
    public static void afficher(Stage stage, String message, Type type) {
        Platform.runLater(() -> {
            Popup popup = new Popup();

            HBox box = new HBox(10);
            box.setAlignment(Pos.CENTER_LEFT);
            box.setPadding(new javafx.geometry.Insets(12, 20, 12, 20));
            box.setMaxWidth(380);

            // Couleur et icône selon le type
            String couleur, icone;
            switch (type) {
                case SUCCES       -> { couleur = "#2e7d32"; icone = "✅"; }
                case ERREUR       -> { couleur = "#c62828"; icone = "❌"; }
                case AVERTISSEMENT-> { couleur = "#e65100"; icone = "⚠️"; }
                default           -> { couleur = "#1565c0"; icone = "ℹ️"; }
            }

            box.setStyle(String.format("""
                -fx-background-color: %s;
                -fx-background-radius: 8;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 12, 0, 0, 4);
            """, couleur));

            Label lblIcone = new Label(icone);
            lblIcone.setFont(Font.font(16));

            Label lblMessage = new Label(message);
            lblMessage.setTextFill(Color.WHITE);
            lblMessage.setFont(Font.font("Helvetica", FontWeight.SEMI_BOLD, 13));
            lblMessage.setWrapText(true);

            box.getChildren().addAll(lblIcone, lblMessage);
            popup.getContent().add(box);

            // Position en bas à droite
            double x = stage.getX() + stage.getWidth()  - 400;
            double y = stage.getY() + stage.getHeight()  - 100 - (popupsActifs.size() * 65);

            popup.show(stage, x, y);
            popupsActifs.add(popup);

            // Auto-fermeture après 3.5 secondes
            Timeline tl = new Timeline(new KeyFrame(Duration.seconds(3.5), e -> {
                popup.hide();
                popupsActifs.remove(popup);
            }));
            tl.play();
        });
    }

    // Raccourcis
    public static void succes(Stage stage, String msg)       { afficher(stage, msg, Type.SUCCES); }
    public static void erreur(Stage stage, String msg)       { afficher(stage, msg, Type.ERREUR); }
    public static void info(Stage stage, String msg)         { afficher(stage, msg, Type.INFO); }
    public static void avertissement(Stage stage, String msg){ afficher(stage, msg, Type.AVERTISSEMENT); }
}
