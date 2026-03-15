package com.esitec.models;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Modèle représentant une séance de cours enregistrée par un enseignant.
 */
public class Seance {

    // Constantes pour les statuts
    public static final String STATUT_EN_ATTENTE = "EN_ATTENTE";
    public static final String STATUT_VALIDE     = "VALIDE";
    public static final String STATUT_REJETE     = "REJETE";

    private int id;
    private int coursId;            // cours concerné
    private String nomCours;        // pour affichage
    private String classeNom;       // pour affichage
    private LocalDate date;         // date de la séance
    private LocalTime heure;        // heure de début
    private int duree;              // durée en minutes
    private String contenu;         // contenu du cours dispensé
    private String observations;    // observations de l'enseignant
    private String statut;          // EN_ATTENTE / VALIDE / REJETE
    private String commentaireRejet;// commentaire du responsable si rejeté
    private int enseignantId;       // enseignant qui a créé la séance

    // Constructeur vide
    public Seance() {
        this.statut = STATUT_EN_ATTENTE;
    }

    // Constructeur complet
    public Seance(int id, int coursId, LocalDate date, LocalTime heure, int duree,
                  String contenu, String observations, String statut, int enseignantId) {
        this.id = id;
        this.coursId = coursId;
        this.date = date;
        this.heure = heure;
        this.duree = duree;
        this.contenu = contenu;
        this.observations = observations;
        this.statut = statut;
        this.enseignantId = enseignantId;
    }

    // Constructeur pour création
    public Seance(int coursId, LocalDate date, LocalTime heure, int duree,
                  String contenu, String observations, int enseignantId) {
        this.coursId = coursId;
        this.date = date;
        this.heure = heure;
        this.duree = duree;
        this.contenu = contenu;
        this.observations = observations;
        this.statut = STATUT_EN_ATTENTE;
        this.enseignantId = enseignantId;
    }

    // ===== GETTERS ET SETTERS =====

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCoursId() { return coursId; }
    public void setCoursId(int coursId) { this.coursId = coursId; }

    public String getNomCours() { return nomCours; }
    public void setNomCours(String nomCours) { this.nomCours = nomCours; }

    public String getClasseNom() { return classeNom; }
    public void setClasseNom(String classeNom) { this.classeNom = classeNom; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getHeure() { return heure; }
    public void setHeure(LocalTime heure) { this.heure = heure; }

    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getCommentaireRejet() { return commentaireRejet; }
    public void setCommentaireRejet(String commentaireRejet) { this.commentaireRejet = commentaireRejet; }

    public int getEnseignantId() { return enseignantId; }
    public void setEnseignantId(int enseignantId) { this.enseignantId = enseignantId; }

    // Retourne true si la séance est encore modifiable (pas encore validée)
    public boolean isModifiable() {
        return STATUT_EN_ATTENTE.equals(statut) || STATUT_REJETE.equals(statut);
    }

    @Override
    public String toString() {
        return date + " - " + nomCours + " (" + statut + ")";
    }
}
