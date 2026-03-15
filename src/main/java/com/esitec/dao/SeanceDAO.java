package com.esitec.dao;

import com.esitec.models.Seance;
import com.esitec.utils.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour les séances de cours.
 */
public class SeanceDAO {

    /**
     * Ajoute une nouvelle séance.
     */
    public boolean ajouter(Seance s) {
        String sql = """
            INSERT INTO seances (cours_id, date, heure, duree, contenu, observations, statut, enseignant_id)
            VALUES (?,?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, s.getCoursId());
            ps.setString(2, s.getDate().toString());
            ps.setString(3, s.getHeure().toString());
            ps.setInt(4, s.getDuree());
            ps.setString(5, s.getContenu());
            ps.setString(6, s.getObservations());
            ps.setString(7, Seance.STATUT_EN_ATTENTE);
            ps.setInt(8, s.getEnseignantId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur ajout séance : " + e.getMessage());
            return false;
        }
    }

    /**
     * Modifie une séance existante (seulement si non validée).
     */
    public boolean modifier(Seance s) {
        String sql = """
            UPDATE seances SET cours_id=?, date=?, heure=?, duree=?, contenu=?, observations=?
            WHERE id=? AND statut != 'VALIDE'
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, s.getCoursId());
            ps.setString(2, s.getDate().toString());
            ps.setString(3, s.getHeure().toString());
            ps.setInt(4, s.getDuree());
            ps.setString(5, s.getContenu());
            ps.setString(6, s.getObservations());
            ps.setInt(7, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur modification séance : " + e.getMessage());
            return false;
        }
    }

    /**
     * Valide ou rejette une séance (action du responsable de classe).
     */
    public boolean changerStatut(int id, String statut, String commentaire) {
        String sql = "UPDATE seances SET statut=?, commentaire_rejet=? WHERE id=?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setString(2, commentaire);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur changement statut séance : " + e.getMessage());
            return false;
        }
    }

    /**
     * Retourne les séances d'un enseignant.
     */
    public List<Seance> getSeancesEnseignant(int enseignantId) {
        String sql = """
            SELECT s.*, c.matiere, c.classe
            FROM seances s
            JOIN cours c ON s.cours_id = c.id
            WHERE s.enseignant_id = ?
            ORDER BY s.date DESC, s.heure DESC
        """;
        return executerRequeteSeances(sql, enseignantId);
    }

    /**
     * Retourne les séances d'une classe.
     */
    public List<Seance> getSeancesClasse(String classe) {
        String sql = """
            SELECT s.*, c.matiere, c.classe
            FROM seances s
            JOIN cours c ON s.cours_id = c.id
            WHERE c.classe = ?
            ORDER BY s.date DESC, s.heure DESC
        """;
        List<Seance> liste = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, classe);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(construireSeance(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur récupération séances classe : " + e.getMessage());
        }
        return liste;
    }

    /**
     * Retourne toutes les séances (pour le chef de département).
     */
    public List<Seance> getToutesSeances() {
        String sql = """
            SELECT s.*, c.matiere, c.classe
            FROM seances s
            JOIN cours c ON s.cours_id = c.id
            ORDER BY s.date DESC
        """;
        List<Seance> liste = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(construireSeance(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur récupération toutes séances : " + e.getMessage());
        }
        return liste;
    }

    /**
     * Statistiques : nombre de séances par statut.
     */
    public int compterSeancesParStatut(String statut) {
        String sql = "SELECT COUNT(*) FROM seances WHERE statut = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, statut);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur comptage séances : " + e.getMessage());
        }
        return 0;
    }

    /**
     * Total des heures effectuées pour un cours donné.
     */
    public int totalHeuresCours(int coursId) {
        String sql = "SELECT COALESCE(SUM(duree), 0) FROM seances WHERE cours_id = ? AND statut = 'VALIDE'";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, coursId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur calcul heures cours : " + e.getMessage());
        }
        return 0;
    }

    // Méthode utilitaire pour les requêtes avec int
    private List<Seance> executerRequeteSeances(String sql, int param) {
        List<Seance> liste = new ArrayList<>();
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(construireSeance(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur requête séances : " + e.getMessage());
        }
        return liste;
    }

    /**
     * Construit un objet Seance depuis un ResultSet.
     */
    private Seance construireSeance(ResultSet rs) throws SQLException {
        Seance s = new Seance();
        s.setId(rs.getInt("id"));
        s.setCoursId(rs.getInt("cours_id"));
        s.setDate(LocalDate.parse(rs.getString("date")));
        s.setHeure(LocalTime.parse(rs.getString("heure")));
        s.setDuree(rs.getInt("duree"));
        s.setContenu(rs.getString("contenu"));
        s.setObservations(rs.getString("observations"));
        s.setStatut(rs.getString("statut"));
        s.setCommentaireRejet(rs.getString("commentaire_rejet"));
        s.setEnseignantId(rs.getInt("enseignant_id"));
        s.setNomCours(rs.getString("matiere"));
        s.setClasseNom(rs.getString("classe"));
        return s;
    }
}
