package sn.cheikh.projet_java_fx.controllers;

import sn.cheikh.projet_java_fx.dao.UtilisateurDAO;
import sn.cheikh.projet_java_fx.exceptions.AuthenticationException;
import sn.cheikh.projet_java_fx.models.Utilisateur;
import sn.cheikh.projet_java_fx.services.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @FXML
    public void initialize() {
        // Permettre la connexion avec la touche Entrée
        passwordField.setOnAction(e -> handleLogin());

        // Cacher le message d'erreur au départ
        if (errorLabel != null) {
            errorLabel.setVisible(false);
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validation des champs
        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        try {
            // Authentification
            Utilisateur utilisateur = utilisateurDAO.authenticate(username, password);

            // Enregistrer la session
            SessionManager.getInstance().setUtilisateurConnecte(utilisateur);

            // Message de succès
            System.out.println("✓ Connexion réussie pour: " + utilisateur.getUsername()
                    + " (Rôle: " + utilisateur.getRole() + ")");

            // Ouvrir le dashboard approprié
            openDashboard(utilisateur);

        } catch (AuthenticationException e) {
            showError(e.getMessage());
            passwordField.clear();
            passwordField.requestFocus();
        } catch (Exception e) {
            showError("Erreur de connexion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void openDashboard(Utilisateur utilisateur) throws Exception {
        Stage stage = (Stage) loginButton.getScene().getWindow();

        // Choisir le FXML selon le rôle
        String fxmlFile = utilisateur.isAdmin() ?
                "/fxml/AdminDashboard.fxml" :
                "/fxml/UserDashboard.fxml";

        // Charger la nouvelle interface
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
        Parent root = loader.load();

        // Créer la nouvelle scène
        Scene scene = new Scene(root);

        // Changer le titre de la fenêtre
        stage.setTitle(utilisateur.isAdmin() ?
                "Dashboard Administrateur - " + utilisateur.getUsername() :
                "Dashboard Utilisateur - " + utilisateur.getUsername());

        // Afficher la nouvelle scène
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setVisible(true);
        } else {
            // Si le label n'existe pas dans le FXML, afficher une alerte
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }
    }

    @FXML
    private void handleClearFields() {
        usernameField.clear();
        passwordField.clear();
        if (errorLabel != null) {
            errorLabel.setVisible(false);
        }
        usernameField.requestFocus();
    }
}