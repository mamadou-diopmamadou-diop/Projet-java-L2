package com.esitec.models;

/**
 * Modèle représentant un cours assigné à un enseignant pour une classe.
 */
public class Cours {

    private int id;
    private String matiere;         // nom de la matière (ex: Mathématiques)
    private String classe;          // nom de la classe (ex: L1 Info)
    private int enseignantId;       // ID de l'enseignant assigné
    private String nomEnseignant;   // nom complet de l'enseignant (pour affichage)
    private int volumeHoraire;      // nombre d'heures total prévu

    // Constructeur vide
    public Cours() {}

    // Constructeur complet
    public Cours(int id, String matiere, String classe, int enseignantId, int volumeHoraire) {
        this.id = id;
        this.matiere = matiere;
        this.classe = classe;
        this.enseignantId = enseignantId;
        this.volumeHoraire = volumeHoraire;
    }

    // Constructeur sans id (pour création)
    public Cours(String matiere, String classe, int enseignantId, int volumeHoraire) {
        this.matiere = matiere;
        this.classe = classe;
        this.enseignantId = enseignantId;
        this.volumeHoraire = volumeHoraire;
    }

    // ===== GETTERS ET SETTERS =====

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMatiere() { return matiere; }
    public void setMatiere(String matiere) { this.matiere = matiere; }

    public String getClasse() { return classe; }
    public void setClasse(String classe) { this.classe = classe; }

    public int getEnseignantId() { return enseignantId; }
    public void setEnseignantId(int enseignantId) { this.enseignantId = enseignantId; }

    public String getNomEnseignant() { return nomEnseignant; }
    public void setNomEnseignant(String nomEnseignant) { this.nomEnseignant = nomEnseignant; }

    public int getVolumeHoraire() { return volumeHoraire; }
    public void setVolumeHoraire(int volumeHoraire) { this.volumeHoraire = volumeHoraire; }

    @Override
    public String toString() {
        return matiere + " - " + classe;
    }
}
