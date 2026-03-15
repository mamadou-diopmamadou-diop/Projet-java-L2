package com.esitec.utils;

import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:cahier_texte.db";
    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true);
        }
        return connection;
    }

    public static void initialiserBase() {
        try (Statement stmt = getConnection().createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS utilisateurs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nom TEXT NOT NULL," +
                "prenom TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "mot_de_passe TEXT NOT NULL," +
                "role TEXT NOT NULL," +
                "actif INTEGER DEFAULT 0)");

            stmt.execute("CREATE TABLE IF NOT EXISTS cours (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "matiere TEXT NOT NULL," +
                "classe TEXT NOT NULL," +
                "enseignant_id INTEGER NOT NULL," +
                "volume_horaire INTEGER DEFAULT 0," +
                "FOREIGN KEY (enseignant_id) REFERENCES utilisateurs(id))");

            stmt.execute("CREATE TABLE IF NOT EXISTS seances (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "cours_id INTEGER NOT NULL," +
                "date TEXT NOT NULL," +
                "heure TEXT NOT NULL," +
                "duree INTEGER NOT NULL," +
                "contenu TEXT NOT NULL," +
                "observations TEXT," +
                "statut TEXT DEFAULT 'EN_ATTENTE'," +
                "commentaire_rejet TEXT," +
                "enseignant_id INTEGER NOT NULL," +
                "FOREIGN KEY (cours_id) REFERENCES cours(id)," +
                "FOREIGN KEY (enseignant_id) REFERENCES utilisateurs(id))");

            // Journal d'activité
            stmt.execute("CREATE TABLE IF NOT EXISTS journal (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "utilisateur_id INTEGER," +
                "action TEXT NOT NULL," +
                "details TEXT," +
                "date_heure TEXT NOT NULL)");

            // Compte admin
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM utilisateurs WHERE email = 'chef@esitec.sn'");
            if (rs.next() && rs.getInt(1) == 0) {
                String hash = BCrypt.hashpw("admin123", BCrypt.gensalt());
                PreparedStatement ps = getConnection().prepareStatement(
                    "INSERT INTO utilisateurs (nom, prenom, email, mot_de_passe, role, actif) VALUES (?,?,?,?,?,?)");
                ps.setString(1, "Admin"); ps.setString(2, "Chef");
                ps.setString(3, "chef@esitec.sn"); ps.setString(4, hash);
                ps.setString(5, "CHEF_DEPARTEMENT"); ps.setInt(6, 1);
                ps.executeUpdate();
                System.out.println("Compte admin créé : chef@esitec.sn / admin123");
            }

            // Données de démo
            chargerDonneesDemo();

            System.out.println("Base de données initialisée.");
        } catch (SQLException e) {
            System.err.println("Erreur initialisation base : " + e.getMessage());
        }
    }

    private static void chargerDonneesDemo() throws SQLException {
        ResultSet rs = getConnection().createStatement()
            .executeQuery("SELECT COUNT(*) FROM utilisateurs WHERE role != 'CHEF_DEPARTEMENT'");
        if (rs.next() && rs.getInt(1) > 0) return; // Déjà chargé

        System.out.println("Chargement des données de démo...");
        Statement stmt = getConnection().createStatement();

        // Enseignants
        String[][] ens = {
            {"Diallo","Moussa","moussa.diallo@esitec.sn","ens123"},
            {"Ndiaye","Fatou","fatou.ndiaye@esitec.sn","ens123"},
            {"Sow","Ibrahima","ibrahima.sow@esitec.sn","ens123"},
        };
        for (String[] e : ens) {
            String hash = BCrypt.hashpw(e[3], BCrypt.gensalt());
            PreparedStatement ps = getConnection().prepareStatement(
                "INSERT INTO utilisateurs (nom,prenom,email,mot_de_passe,role,actif) VALUES (?,?,?,?,?,1)");
            ps.setString(1,e[0]); ps.setString(2,e[1]); ps.setString(3,e[2]);
            ps.setString(4,hash); ps.setString(5,"ENSEIGNANT"); ps.executeUpdate();
        }

        // Responsables
        String[][] resp = {
            {"Ba","Aminata","aminata.ba@esitec.sn","resp123","L2 INFO"},
            {"Fall","Omar","omar.fall@esitec.sn","resp123","L3 GES"},
        };
        for (String[] r : resp) {
            String hash = BCrypt.hashpw(r[3], BCrypt.gensalt());
            PreparedStatement ps = getConnection().prepareStatement(
                "INSERT INTO utilisateurs (nom,prenom,email,mot_de_passe,role,actif) VALUES (?,?,?,?,?,1)");
            ps.setString(1,r[0]); ps.setString(2,r[1]); ps.setString(3,r[2]);
            ps.setString(4,hash); ps.setString(5,"RESPONSABLE_CLASSE"); ps.executeUpdate();
        }

        // Cours
        String[][] cours = {
            {"Programmation Java","L2 INFO","moussa.diallo@esitec.sn","40"},
            {"Algorithmes","L2 INFO","ibrahima.sow@esitec.sn","30"},
            {"Base de Données","L3 GES","fatou.ndiaye@esitec.sn","35"},
            {"Réseaux","L3 GES","ibrahima.sow@esitec.sn","30"},
            {"Marketing Digital","L3 GES","fatou.ndiaye@esitec.sn","25"},
        };
        for (String[] c : cours) {
            ResultSet ensId = getConnection().createStatement()
                .executeQuery("SELECT id FROM utilisateurs WHERE email='" + c[2] + "'");
            if (ensId.next()) {
                PreparedStatement ps = getConnection().prepareStatement(
                    "INSERT INTO cours (matiere,classe,enseignant_id,volume_horaire) VALUES (?,?,?,?)");
                ps.setString(1,c[0]); ps.setString(2,c[1]);
                ps.setInt(3,ensId.getInt(1)); ps.setInt(4,Integer.parseInt(c[3]));
                ps.executeUpdate();
            }
        }

        // Séances de démo
        String[][] seances = {
            {"1","2025-01-10","08:00","120","Introduction à Java et POO","Premier cours de l'année","VALIDE"},
            {"1","2025-01-17","08:00","120","Classes et objets en Java","Exercices pratiques","VALIDE"},
            {"1","2025-01-24","08:00","90","Héritage et polymorphisme","TP sur les interfaces","VALIDE"},
            {"1","2025-01-31","08:00","120","Collections Java","ArrayList, HashMap","VALIDE"},
            {"1","2025-02-07","08:00","90","JavaFX - Introduction","Création de fenêtres","VALIDE"},
            {"1","2025-02-14","08:00","120","JavaFX - Layouts","BorderPane, VBox, HBox","REJETE"},
            {"1","2025-02-21","08:00","90","JDBC et bases de données","Connexion SQLite","EN_ATTENTE"},
            {"2","2025-01-12","10:00","90","Tri et recherche","Algorithmes de tri classiques","VALIDE"},
            {"2","2025-01-19","10:00","90","Récursivité","Exemples et exercices","VALIDE"},
            {"2","2025-01-26","10:00","120","Graphes","BFS et DFS","EN_ATTENTE"},
            {"3","2025-01-08","14:00","120","Introduction aux SGBD","SQL de base","VALIDE"},
            {"3","2025-01-15","14:00","90","Jointures SQL","INNER, LEFT, RIGHT JOIN","VALIDE"},
            {"3","2025-01-22","14:00","120","Normalisation","1NF, 2NF, 3NF","VALIDE"},
            {"3","2025-01-29","14:00","90","Transactions","COMMIT, ROLLBACK","EN_ATTENTE"},
            {"4","2025-01-09","16:00","120","Modèle OSI","Les 7 couches","VALIDE"},
            {"4","2025-01-16","16:00","90","TCP/IP","Protocoles de base","VALIDE"},
            {"5","2025-01-11","10:00","90","SEO et SEM","Référencement naturel","VALIDE"},
            {"5","2025-01-18","10:00","120","Réseaux sociaux","Stratégie digitale","EN_ATTENTE"},
        };

        for (String[] s : seances) {
            // Récupérer l'enseignant du cours
            ResultSet cr = getConnection().createStatement()
                .executeQuery("SELECT enseignant_id FROM cours WHERE id=" + s[0]);
            if (cr.next()) {
                int ensId = cr.getInt(1);
                PreparedStatement ps = getConnection().prepareStatement(
                    "INSERT INTO seances (cours_id,date,heure,duree,contenu,observations,statut,enseignant_id) VALUES (?,?,?,?,?,?,?,?)");
                ps.setInt(1,Integer.parseInt(s[0])); ps.setString(2,s[1]); ps.setString(3,s[2]);
                ps.setInt(4,Integer.parseInt(s[3])); ps.setString(5,s[4]); ps.setString(6,s[5]);
                ps.setString(7,s[6]); ps.setInt(8,ensId);
                ps.executeUpdate();
            }
        }

        // Journal d'activité de démo
        String[][] journalDemo = {
            {"1","CONNEXION","Chef Admin connecté","2025-01-08 07:55:00"},
            {"1","AJOUT_UTILISATEUR","Enseignant Moussa Diallo ajouté","2025-01-08 08:10:00"},
            {"1","AJOUT_COURS","Cours Programmation Java assigné à L2 INFO","2025-01-08 08:15:00"},
            {"1","VALIDATION_SEANCE","Séance du 10/01 validée","2025-01-10 10:00:00"},
            {"1","ENVOI_EMAIL","Email envoyé à moussa.diallo@esitec.sn","2025-01-15 09:00:00"},
        };
        for (String[] j : journalDemo) {
            PreparedStatement ps = getConnection().prepareStatement(
                "INSERT INTO journal (utilisateur_id,action,details,date_heure) VALUES (?,?,?,?)");
            ps.setInt(1,Integer.parseInt(j[0])); ps.setString(2,j[1]);
            ps.setString(3,j[2]); ps.setString(4,j[3]);
            ps.executeUpdate();
        }

        System.out.println("Données de démo chargées !");
    }

    public static void logAction(int utilisateurId, String action, String details) {
        try {
            PreparedStatement ps = getConnection().prepareStatement(
                "INSERT INTO journal (utilisateur_id,action,details,date_heure) VALUES (?,?,?,datetime('now','localtime'))");
            ps.setInt(1, utilisateurId);
            ps.setString(2, action);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur journal : " + e.getMessage());
        }
    }

    public static void fermerConnexion() {
        try { if (connection != null && !connection.isClosed()) connection.close(); }
        catch (SQLException e) { System.err.println("Erreur fermeture : " + e.getMessage()); }
    }
}
