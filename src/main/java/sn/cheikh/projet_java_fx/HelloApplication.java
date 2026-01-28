package sn.cheikh.projet_java_fx;

import sn.cheikh.projet_java_fx.utils.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Test de connexion à la base de données
            if (!DatabaseConnection.testConnection()) {
                showDatabaseError();
                return;
            }

            // Charger l'interface de connexion
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);

            primaryStage.setTitle("Gestion - Connexion");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

            System.out.println("═══════════════════════════════════════════════");
            System.out.println("  Application JavaFX démarrée avec succès !");
            System.out.println("═══════════════════════════════════════════════");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur au démarrage: " + e.getMessage());
        }
    }

    @Override
    public void stop() {
        // Fermer la connexion à la base de données lors de la fermeture
        DatabaseConnection.closeConnection();
        System.out.println("\n✓ Application fermée proprement.");
    }

    private void showDatabaseError() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR
        );
        alert.setTitle("Erreur de connexion");
        alert.setHeaderText("Impossible de se connecter à la base de données");
        alert.setContentText(
                "Vérifiez que:\n" +
                        "1. XAMPP est démarré\n" +
                        "2. MySQL est actif (bouton vert)\n" +
                        "3. La base 'gestion_db' existe dans phpMyAdmin\n" +
                        "4. Les identifiants dans database.properties sont corrects\n\n" +
                        "Par défaut XAMPP utilise:\n" +
                        "- Username: root\n" +
                        "- Password: (vide)"
        );
        alert.showAndWait();
        System.exit(1);
    }

    public static void main(String[] args) {
        launch(args);
    }
}