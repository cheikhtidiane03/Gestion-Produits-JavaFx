package sn.cheikh.projet_java_fx.dao;

import sn.cheikh.projet_java_fx.models.Produit;
import sn.cheikh.projet_java_fx.utils.DatabaseConnection;
import sn.cheikh.projet_java_fx.utils.ValidationUtil;
import sn.cheikh.projet_java_fx.exceptions.ValidationException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {

    public boolean addProduit(Produit produit) throws ValidationException, SQLException {
        ValidationUtil.validateLibelle(produit.getLibelle());
        ValidationUtil.validatePrix(produit.getPrix());
        ValidationUtil.validateQuantite(produit.getQuantite());

        String sql = "INSERT INTO produit (libelle, prix, quantite, utilisateur_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, produit.getLibelle());
            stmt.setDouble(2, produit.getPrix());
            stmt.setInt(3, produit.getQuantite());
            stmt.setInt(4, produit.getUtilisateurId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean updateProduit(Produit produit) throws ValidationException, SQLException {
        ValidationUtil.validateLibelle(produit.getLibelle());
        ValidationUtil.validatePrix(produit.getPrix());
        ValidationUtil.validateQuantite(produit.getQuantite());

        String sql = "UPDATE produit SET libelle = ?, prix = ?, quantite = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, produit.getLibelle());
            stmt.setDouble(2, produit.getPrix());
            stmt.setInt(3, produit.getQuantite());
            stmt.setInt(4, produit.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean deleteProduit(int id) throws SQLException {
        String sql = "DELETE FROM produit WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public List<Produit> getProduitsByUtilisateur(int utilisateurId) throws SQLException {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produit WHERE utilisateur_id = ? ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, utilisateurId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                produits.add(extractProduitFromResultSet(rs));
            }
        }

        return produits;
    }

    public Produit getProduitById(int id) throws SQLException {
        String sql = "SELECT * FROM produit WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractProduitFromResultSet(rs);
            }
        }

        return null;
    }

    public List<Produit> getAllProduits() throws SQLException {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produit ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                produits.add(extractProduitFromResultSet(rs));
            }
        }

        return produits;
    }

    private Produit extractProduitFromResultSet(ResultSet rs) throws SQLException {
        Produit produit = new Produit();
        produit.setId(rs.getInt("id"));
        produit.setLibelle(rs.getString("libelle"));
        produit.setPrix(rs.getDouble("prix"));
        produit.setQuantite(rs.getInt("quantite"));
        produit.setUtilisateurId(rs.getInt("utilisateur_id"));

        Timestamp timestamp = rs.getTimestamp("date_ajout");
        if (timestamp != null) {
            produit.setDateAjout(timestamp.toLocalDateTime());
        }

        return produit;
    }
}