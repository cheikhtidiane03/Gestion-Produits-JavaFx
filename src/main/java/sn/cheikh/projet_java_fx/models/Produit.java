package sn.cheikh.projet_java_fx.models;

import java.time.LocalDateTime;

public class Produit {
    private int id;
    private String libelle;
    private double prix;
    private int quantite;
    private int utilisateurId;
    private LocalDateTime dateAjout;

    // Constructeur vide
    public Produit() {}

    // Constructeur avec paramètres
    public Produit(String libelle, double prix, int quantite, int utilisateurId) {
        this.libelle = libelle;
        this.prix = prix;
        this.quantite = quantite;
        this.utilisateurId = utilisateurId;
    }

    // Constructeur complet
    public Produit(int id, String libelle, double prix, int quantite, int utilisateurId, LocalDateTime dateAjout) {
        this.id = id;
        this.libelle = libelle;
        this.prix = prix;
        this.quantite = quantite;
        this.utilisateurId = utilisateurId;
        this.dateAjout = dateAjout;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public int getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(int utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public LocalDateTime getDateAjout() {
        return dateAjout;
    }

    public void setDateAjout(LocalDateTime dateAjout) {
        this.dateAjout = dateAjout;
    }

    @Override
    public String toString() {
        return String.format("%s - %.2f € (Qté: %d)", libelle, prix, quantite);
    }
}