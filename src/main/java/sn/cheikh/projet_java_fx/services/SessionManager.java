package sn.cheikh.projet_java_fx.services;

import sn.cheikh.projet_java_fx.models.Utilisateur;

/**
 * Classe Singleton pour gérer la session utilisateur
 */
public class SessionManager {
    private static SessionManager instance;
    private Utilisateur utilisateurConnecte;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setUtilisateurConnecte(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public boolean isConnecte() {
        return utilisateurConnecte != null;
    }

    public boolean isAdmin() {
        return utilisateurConnecte != null && utilisateurConnecte.isAdmin();
    }

    public void deconnecter() {
        utilisateurConnecte = null;
    }
}