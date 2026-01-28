package sn.cheikh.projet_java_fx.controllers;

import sn.cheikh.projet_java_fx.dao.UtilisateurDAO;
import sn.cheikh.projet_java_fx.models.Utilisateur;
import sn.cheikh.projet_java_fx.services.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class AdminDashboardController {
    @FXML private Label welcomeLabel;
    @FXML private Label statusLabel;
    @FXML private TableView<Utilisateur> userTable;
    @FXML private TableColumn<Utilisateur, Integer> idColumn;
    @FXML private TableColumn<Utilisateur, String> usernameColumn;
    @FXML private TableColumn<Utilisateur, String> emailColumn;
    @FXML private TableColumn<Utilisateur, String> roleColumn;
    @FXML private TableColumn<Utilisateur, String> dateColumn;
    @FXML private TableColumn<Utilisateur, Void> actionsColumn;

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private ObservableList<Utilisateur> utilisateurList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTable();
        loadUsers();

        Utilisateur user = SessionManager.getInstance().getUtilisateurConnecte();
        welcomeLabel.setText("Bienvenue, " + user.getUsername());
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));

        dateColumn.setCellValueFactory(cellData -> {
            LocalDateTime date = cellData.getValue().getDateCreation();
            if (date != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                return new javafx.beans.property.SimpleStringProperty(date.format(formatter));
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });

        addActionButtons();
        userTable.setItems(utilisateurList);
    }

    private void addActionButtons() {
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteButton = new Button("Supprimer");

            {
                deleteButton.getStyleClass().add("btn-danger");
                deleteButton.setOnAction(event -> {
                    Utilisateur utilisateur = getTableView().getItems().get(getIndex());
                    handleDeleteUser(utilisateur);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                }
            }
        });
    }

    private void loadUsers() {
        try {
            List<Utilisateur> users = utilisateurDAO.getAllUtilisateurs();
            utilisateurList.clear();
            utilisateurList.addAll(users);
            statusLabel.setText(users.size() + " utilisateur(s) chargé(s)");
        } catch (Exception e) {
            showError("Erreur lors du chargement", e.getMessage());
        }
    }

    @FXML
    private void handleAddUser() {
        Dialog<Utilisateur> dialog = new Dialog<>();
        dialog.setTitle("Ajouter un utilisateur");
        dialog.setHeaderText("Créer un nouvel utilisateur");

        ButtonType saveButtonType = new ButtonType("Sauvegarder", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField usernameField = new TextField();
        TextField emailField = new TextField();
        PasswordField passwordField = new PasswordField();
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("USER", "ADMIN");
        roleCombo.setValue("USER");

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Mot de passe:"), 0, 2);
        grid.add(passwordField, 1, 2);
        grid.add(new Label("Rôle:"), 0, 3);
        grid.add(roleCombo, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Utilisateur newUser = new Utilisateur(
                            usernameField.getText(),
                            emailField.getText(),
                            passwordField.getText(),
                            roleCombo.getValue()
                    );

                    if (utilisateurDAO.addUtilisateur(newUser)) {
                        return newUser;
                    }
                } catch (Exception e) {
                    showError("Erreur d'ajout", e.getMessage());
                }
            }
            return null;
        });

        Optional<Utilisateur> result = dialog.showAndWait();
        result.ifPresent(utilisateur -> {
            showInfo("Succès", "Utilisateur ajouté avec succès");
            handleRefresh();
        });
    }

    private void handleDeleteUser(Utilisateur utilisateur) {
        if (utilisateur.getId() == SessionManager.getInstance().getUtilisateurConnecte().getId()) {
            showError("Erreur", "Vous ne pouvez pas vous supprimer vous-même");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer l'utilisateur");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer " + utilisateur.getUsername() + " ?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (utilisateurDAO.deleteUtilisateur(utilisateur.getId())) {
                    showInfo("Succès", "Utilisateur supprimé");
                    handleRefresh();
                }
            } catch (Exception e) {
                showError("Erreur", e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadUsers();
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().deconnecter();
        try {
            Stage stage = (Stage) userTable.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            Parent root = loader.load();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}