package sn.cheikh.projet_java_fx.dao;

import sn.cheikh.projet_java_fx.models.Utilisateur;
import sn.cheikh.projet_java_fx.utils.DatabaseConnection;
import sn.cheikh.projet_java_fx.utils.PasswordUtil;
import sn.cheikh.projet_java_fx.utils.ValidationUtil;
import sn.cheikh.projet_java_fx.exceptions.ValidationException;
import sn.cheikh.projet_java_fx.exceptions.AuthenticationException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    public Utilisateur authenticate(String username, String password) throws AuthenticationException, SQLException {
        String sql = "SELECT * FROM utilisateur WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String hashedPassword = rs.getString("password");

                if (PasswordUtil.verifyPassword(password, hashedPassword)) {
                    return extractUtilisateurFromResultSet(rs);
                } else {
                    throw new AuthenticationException("Mot de passe incorrect");
                }
            } else {
                throw new AuthenticationException("Utilisateur introuvable");
            }
        }
    }

    public boolean addUtilisateur(Utilisateur utilisateur) throws ValidationException, SQLException {
        ValidationUtil.validateUsername(utilisateur.getUsername());
        ValidationUtil.validateEmail(utilisateur.getEmail());
        ValidationUtil.validatePassword(utilisateur.getPassword());
        ValidationUtil.validateRole(utilisateur.getRole());

        String sql = "INSERT INTO utilisateur (username, email, password, role) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, utilisateur.getUsername());
            stmt.setString(2, utilisateur.getEmail());
            stmt.setString(3, PasswordUtil.hashPassword(utilisateur.getPassword()));
            stmt.setString(4, utilisateur.getRole());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("Ce nom d'utilisateur existe déjà");
        }
    }

    public List<Utilisateur> getAllUtilisateurs() throws SQLException {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                utilisateurs.add(extractUtilisateurFromResultSet(rs));
            }
        }

        return utilisateurs;
    }

    public Utilisateur getUtilisateurById(int id) throws SQLException {
        String sql = "SELECT * FROM utilisateur WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractUtilisateurFromResultSet(rs);
            }
        }

        return null;
    }

    public boolean deleteUtilisateur(int id) throws SQLException {
        String sql = "DELETE FROM utilisateur WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    private Utilisateur extractUtilisateurFromResultSet(ResultSet rs) throws SQLException {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(rs.getInt("id"));
        utilisateur.setUsername(rs.getString("username"));
        utilisateur.setEmail(rs.getString("email"));
        utilisateur.setPassword(rs.getString("password"));
        utilisateur.setRole(rs.getString("role"));

        Timestamp timestamp = rs.getTimestamp("date_creation");
        if (timestamp != null) {
            utilisateur.setDateCreation(timestamp.toLocalDateTime());
        }

        return utilisateur;
    }
}