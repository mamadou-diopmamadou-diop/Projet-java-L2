package com.esitec.dao;

import com.esitec.models.Cours;
import com.esitec.utils.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour les cours.
 */
public class CoursDAO {

    /**
     * Ajoute un nouveau cours.
     */
    public boolean ajouter(Cours cours) {
        String sql = "INSERT INTO cours (matiere, classe, enseignant_id, volume_horaire) VALUES (?,?,?,?)";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, cours.getMatiere());
            ps.setString(2, cours.getClasse());
            ps.setInt(3, cours.getEnseignantId());
            ps.setInt(4, cours.getVolumeHoraire());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur ajout cours : " + e.getMessage());
            return false;
        }
    }

    /**
     * Retourne tous les cours avec le nom de l'enseignant.
     */
    public List<Cours> getTous() {
        List<Cours> liste = new ArrayList<>();
        String sql = """
            SELECT c.*, u.nom || ' ' || u.prenom AS nom_enseignant
            FROM cours c
            JOIN utilisateurs u ON c.enseignant_id = u.id
            ORDER BY c.classe, c.matiere
        """;
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cours c = construireCours(rs);
                c.setNomEnseignant(rs.getString("nom_enseignant"));
                liste.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Erreur récupération cours : " + e.getMessage());
        }
        return liste;
    }

    /**
     * Retourne les cours assignés à un enseignant.
     */
    public List<Cours> getCoursEnseignant(int enseignantId) {
        List<Cours> liste = new ArrayList<>();
        String sql = "SELECT c.*, u.nom || ' ' || u.prenom AS nom_enseignant FROM cours c JOIN utilisateurs u ON c.enseignant_id = u.id WHERE c.enseignant_id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, enseignantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cours c = construireCours(rs);
                c.setNomEnseignant(rs.getString("nom_enseignant"));
                liste.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Erreur récupération cours enseignant : " + e.getMessage());
        }
        return liste;
    }

    /**
     * Retourne les cours d'une classe donnée.
     */
    public List<Cours> getCoursClasse(String classe) {
        List<Cours> liste = new ArrayList<>();
        String sql = "SELECT c.*, u.nom || ' ' || u.prenom AS nom_enseignant FROM cours c JOIN utilisateurs u ON c.enseignant_id = u.id WHERE c.classe = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, classe);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cours c = construireCours(rs);
                c.setNomEnseignant(rs.getString("nom_enseignant"));
                liste.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Erreur récupération cours classe : " + e.getMessage());
        }
        return liste;
    }

    /**
     * Retourne la liste des classes distinctes.
     */
    public List<String> getClasses() {
        List<String> classes = new ArrayList<>();
        String sql = "SELECT DISTINCT classe FROM cours ORDER BY classe";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                classes.add(rs.getString("classe"));
            }
        } catch (SQLException e) {
            System.err.println("Erreur récupération classes : " + e.getMessage());
        }
        return classes;
    }

    /**
     * Supprime un cours.
     */
    public boolean supprimer(int id) {
        String sql = "DELETE FROM cours WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur suppression cours : " + e.getMessage());
            return false;
        }
    }

    /**
     * Construit un objet Cours depuis un ResultSet.
     */
    private Cours construireCours(ResultSet rs) throws SQLException {
        return new Cours(
            rs.getInt("id"),
            rs.getString("matiere"),
            rs.getString("classe"),
            rs.getInt("enseignant_id"),
            rs.getInt("volume_horaire")
        );
    }
}
