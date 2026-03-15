package com.esitec.dao;

import com.esitec.utils.DatabaseManager;
import java.sql.*;
import java.util.*;

public class JournalDAO {

    public static class EntreeJournal {
        public int id;
        public String utilisateurNom;
        public String action;
        public String details;
        public String dateHeure;

        public int getId() { return id; }
        public String getUtilisateurNom() { return utilisateurNom; }
        public String getAction() { return action; }
        public String getDetails() { return details; }
        public String getDateHeure() { return dateHeure; }
    }

    public List<EntreeJournal> getTout() {
        List<EntreeJournal> liste = new ArrayList<>();
        String sql = """
            SELECT j.*, COALESCE(u.nom || ' ' || u.prenom, 'Système') AS nom_user
            FROM journal j
            LEFT JOIN utilisateurs u ON j.utilisateur_id = u.id
            ORDER BY j.date_heure DESC
            LIMIT 200
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                EntreeJournal e = new EntreeJournal();
                e.id = rs.getInt("id");
                e.utilisateurNom = rs.getString("nom_user");
                e.action = rs.getString("action");
                e.details = rs.getString("details");
                e.dateHeure = rs.getString("date_heure");
                liste.add(e);
            }
        } catch (SQLException e) {
            System.err.println("Erreur journal : " + e.getMessage());
        }
        return liste;
    }

    public void effacer() {
        try {
            DatabaseManager.getConnection().createStatement().execute("DELETE FROM journal");
        } catch (SQLException e) {
            System.err.println("Erreur effacement journal : " + e.getMessage());
        }
    }
}
