package com.esitec;

import com.esitec.utils.DatabaseManager;
import com.esitec.views.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Point d'entrée de l'application Cahier de Texte.
 * ESITEC - Groupe SUP de CO Dakar
 *
 * Compte par défaut :
 *   Email    : chef@esitec.sn
 *   Mot de passe : admin123
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Initialiser la base de données au démarrage
        DatabaseManager.initialiserBase();

        // 2. Afficher la page de connexion
        new LoginView(primaryStage).afficher();
    }

    @Override
    public void stop() {
        // Fermer la connexion à la base de données à la fermeture
        DatabaseManager.fermerConnexion();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
