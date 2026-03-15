package com.esitec.controllers;

import com.esitec.dao.UtilisateurDAO;
import com.esitec.models.Utilisateur;

/**
 * Contrôleur d'authentification.
 * Fait le lien entre la vue de connexion et le DAO.
 */
public class AuthController {

    private UtilisateurDAO utilisateurDAO;

    public AuthController() {
        this.utilisateurDAO = new UtilisateurDAO();
    }

    /**
     * Tente une connexion avec email et mot de passe.
     * @return l'utilisateur connecté ou null si échec
     */
    public Utilisateur seConnecter(String email, String motDePasse) {
        return utilisateurDAO.authentifier(email, motDePasse);
    }
}
