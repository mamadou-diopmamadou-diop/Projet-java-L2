package com.esitec.dao;

import com.esitec.models.Utilisateur;
import com.esitec.utils.DatabaseManager;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) pour les utilisateurs.
 * Contient toutes les opérations de base de données liées aux utilisateurs.
 */
public class UtilisateurDAO {

    /**
     * Vérifie les identifiants de connexion.
     * @return l'utilisateur si les identifiants sont corrects, null sinon
     */
    public Utilisateur authentifier(String email, String motDePasse) {
        String sql = "SELECT * FROM utilisateurs WHERE email = ? AND actif = 1";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String hashStocke = rs.getString("mot_de_passe");
                // Vérification du mot de passe avec BCrypt
                if (BCrypt.checkpw(motDePasse, hashStocke)) {
                    return construireUtilisateur(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur authentification : " + e.getMessage());
        }
        return null;
    }

    /**
     * Ajoute un nouvel utilisateur dans la base de données.
     * Le mot de passe est hashé avant stockage.
     */
    public boolean ajouter(Utilisateur u) {
        String sql = "INSERT INTO utilisateurs (nom, prenom, email, mot_de_passe, role, actif) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            // Hashage du mot de passe
            ps.setString(4, BCrypt.hashpw(u.getMotDePasse(), BCrypt.gensalt()));
            ps.setString(5, u.getRole());
            ps.setInt(6, u.isActif() ? 1 : 0);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur ajout utilisateur : " + e.getMessage());
            return false;
        }
    }

    /**
     * Retourne tous les utilisateurs selon leur rôle.
     */
    public List<Utilisateur> getParRole(String role) {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs WHERE role = ? ORDER BY nom, prenom";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(construireUtilisateur(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur récupération utilisateurs : " + e.getMessage());
        }
        return liste;
    }

    /**
     * Retourne tous les utilisateurs en attente de validation.
     */
    public List<Utilisateur> getEnAttenteValidation() {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs WHERE actif = 0 ORDER BY nom";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(construireUtilisateur(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur récupération utilisateurs en attente : " + e.getMessage());
        }
        return liste;
    }

    /**
     * Retourne tous les utilisateurs.
     */
    public List<Utilisateur> getTous() {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs ORDER BY role, nom";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(construireUtilisateur(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur récupération tous utilisateurs : " + e.getMessage());
        }
        return liste;
    }

    /**
     * Active ou désactive un compte utilisateur.
     */
    public boolean validerCompte(int id, boolean actif) {
        String sql = "UPDATE utilisateurs SET actif = ? WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, actif ? 1 : 0);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur validation compte : " + e.getMessage());
            return false;
        }
    }

    /**
     * Supprime un utilisateur par son ID.
     */
    public boolean supprimer(int id) {
        String sql = "DELETE FROM utilisateurs WHERE id = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur suppression utilisateur : " + e.getMessage());
            return false;
        }
    }

    /**
     * Vérifie si un email est déjà utilisé.
     */
    public boolean emailExiste(String email) {
        String sql = "SELECT COUNT(*) FROM utilisateurs WHERE email = ?";
        try (PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Construit un objet Utilisateur depuis un ResultSet.
     */
    private Utilisateur construireUtilisateur(ResultSet rs) throws SQLException {
        return new Utilisateur(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("prenom"),
            rs.getString("email"),
            rs.getString("mot_de_passe"),
            rs.getString("role"),
            rs.getInt("actif") == 1
        );
    }
}
