# 📚 Cahier de Texte Numérique — ESITEC

Application de gestion numérique du cahier de texte avec génération de fiche de suivi pédagogique.

**Projet POO Java — ESITEC, Groupe SUP de CO Dakar**

---

## 🚀 Démarrage rapide

### Prérequis
- Java 17 ou supérieur
- Maven 3.8+

### Lancer l'application

```bash
# Cloner / se placer dans le dossier
cd cahier-texte

# Compiler et lancer
mvn javafx:run
```

### Compte par défaut (Chef de département)
| Email | Mot de passe |
|-------|-------------|
| chef@esitec.sn | admin123 |

---

## 👥 Rôles utilisateurs

### 👨‍💼 Chef de Département
- Gestion des utilisateurs (ajout, validation, désactivation)
- Assignation des cours aux enseignants
- Vue globale des statistiques
- Génération de fiches PDF pour tous les cours

### 👨‍🏫 Enseignant
- Consultation de ses cours assignés
- Ajout et modification de séances (avant validation)
- Historique de ses séances
- Génération de sa propre fiche de suivi PDF

### 👤 Responsable de Classe
- Consultation du cahier de texte de sa classe
- Validation ou rejet des séances avec commentaires
- Suivi de l'avancement du programme

---

## 🏗 Architecture du projet

```
src/main/java/com/esitec/
├── MainApp.java                    # Point d'entrée
├── models/
│   ├── Utilisateur.java            # Modèle utilisateur
│   ├── Cours.java                  # Modèle cours
│   └── Seance.java                 # Modèle séance
├── dao/
│   ├── UtilisateurDAO.java         # Accès BDD utilisateurs
│   ├── CoursDAO.java               # Accès BDD cours
│   └── SeanceDAO.java              # Accès BDD séances
├── controllers/
│   └── AuthController.java         # Logique d'authentification
├── views/
│   ├── LoginView.java              # Page de connexion
│   ├── DashboardChefView.java      # Interface Chef
│   ├── DashboardEnseignantView.java # Interface Enseignant
│   └── DashboardResponsableView.java # Interface Responsable
└── utils/
    ├── DatabaseManager.java        # Connexion SQLite
    └── PdfGenerator.java           # Génération PDF (iText)
```

## 🛠 Technologies utilisées

| Technologie | Usage |
|-------------|-------|
| Java 17 | Langage principal |
| JavaFX 21 | Interface graphique |
| SQLite | Base de données locale |
| iText 5 | Génération de PDF |
| BCrypt | Hashage des mots de passe |
| Maven | Gestion des dépendances |
| JUnit 5 | Tests unitaires |

---

## 📊 Modèle de données

```
utilisateurs (id, nom, prenom, email, mot_de_passe, role, actif)
cours (id, matiere, classe, enseignant_id, volume_horaire)
seances (id, cours_id, date, heure, duree, contenu, observations, statut, commentaire_rejet, enseignant_id)
```

### Statuts des séances
- `EN_ATTENTE` : créée par l'enseignant, en attente de validation
- `VALIDE` : approuvée par le responsable de classe
- `REJETE` : rejetée avec commentaire

---

## 📄 Génération de fiche PDF

La fiche de suivi pédagogique contient :
- Informations du cours (matière, classe, enseignant)
- Tableau de toutes les séances avec leur statut
- Résumé statistique (total séances, heures effectuées vs prévues)

---

## 👨‍💻 Équipe de développement

Projet réalisé dans le cadre du cours de Programmation Orientée Objet — ESITEC 2026.

**Présentation : Mardi 17 Mars 2026 à 08h00**
