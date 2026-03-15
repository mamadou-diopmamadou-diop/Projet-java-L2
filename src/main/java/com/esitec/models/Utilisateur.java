package com.esitec.models;

/**
 * Modèle représentant un utilisateur du système.
 * Un utilisateur peut être : CHEF_DEPARTEMENT, ENSEIGNANT, ou RESPONSABLE_CLASSE
 */
public class Utilisateur {

    // Constantes pour les rôles
    public static final String ROLE_CHEF = "CHEF_DEPARTEMENT";
    public static final String ROLE_ENSEIGNANT = "ENSEIGNANT";
    public static final String ROLE_RESPONSABLE = "RESPONSABLE_CLASSE";

    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private String role;
    private boolean actif; // compte validé ou non

    // Constructeur vide
    public Utilisateur() {}

    // Constructeur complet
    public Utilisateur(int id, String nom, String prenom, String email, String motDePasse, String role, boolean actif) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.actif = actif;
    }

    // Constructeur sans id (pour création)
    public Utilisateur(String nom, String prenom, String email, String motDePasse, String role) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.actif = false; // par défaut inactif, en attente de validation
    }

    // ===== GETTERS ET SETTERS =====

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    // Retourne le nom complet
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    @Override
    public String toString() {
        return getNomComplet() + " (" + role + ")";
    }
}
