package sn.cheikh.projet_java_fx.controllers;

import sn.cheikh.projet_java_fx.dao.ProduitDAO;
import sn.cheikh.projet_java_fx.models.Produit;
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

public class UserDashboardController {
    @FXML private Label welcomeLabel;
    @FXML private Label statusLabel;
    @FXML private Label totalProductsLabel;
    @FXML private Label totalValueLabel;
    @FXML private Label totalStockLabel;
    @FXML private TableView<Produit> productTable;
    @FXML private TableColumn<Produit, Integer> idColumn;
    @FXML private TableColumn<Produit, String> libelleColumn;
    @FXML private TableColumn<Produit, Double> prixColumn;
    @FXML private TableColumn<Produit, Integer> quantiteColumn;
    @FXML private TableColumn<Produit, String> dateColumn;

    private ProduitDAO produitDAO = new ProduitDAO();
    private ObservableList<Produit> produitList = FXCollections.observableArrayList();
    private Utilisateur currentUser;

    @FXML
    public void initialize() {
        currentUser = SessionManager.getInstance().getUtilisateurConnecte();
        setupTable();
        loadProducts();
        welcomeLabel.setText("Bienvenue, " + currentUser.getUsername());
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        libelleColumn.setCellValueFactory(new PropertyValueFactory<>("libelle"));
        prixColumn.setCellValueFactory(new PropertyValueFactory<>("prix"));
        quantiteColumn.setCellValueFactory(new PropertyValueFactory<>("quantite"));

        prixColumn.setCellFactory(column -> new TableCell<Produit, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f €", item));
                }
            }
        });

        dateColumn.setCellValueFactory(cellData -> {
            LocalDateTime date = cellData.getValue().getDateAjout();
            if (date != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                return new javafx.beans.property.SimpleStringProperty(date.format(formatter));
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });

        productTable.setItems(produitList);
    }

    private void loadProducts() {
        try {
            List<Produit> produits = produitDAO.getProduitsByUtilisateur(currentUser.getId());
            produitList.clear();
            produitList.addAll(produits);
            updateStatistics(produits);
            statusLabel.setText(produits.size() + " produit(s) chargé(s)");
        } catch (Exception e) {
            showError("Erreur lors du chargement", e.getMessage());
        }
    }

    private void updateStatistics(List<Produit> produits) {
        int totalProducts = produits.size();
        double totalValue = produits.stream()
                .mapToDouble(p -> p.getPrix() * p.getQuantite())
                .sum();
        int totalStock = produits.stream()
                .mapToInt(Produit::getQuantite)
                .sum();

        totalProductsLabel.setText(String.valueOf(totalProducts));
        totalValueLabel.setText(String.format("%.2f €", totalValue));
        totalStockLabel.setText(String.valueOf(totalStock));
    }

    @FXML
    private void handleAddProduct() {
        Dialog<Produit> dialog = createProductDialog("Ajouter un produit", null);

        Optional<Produit> result = dialog.showAndWait();
        result.ifPresent(produit -> {
            try {
                produit.setUtilisateurId(currentUser.getId());
                if (produitDAO.addProduit(produit)) {
                    showInfo("Succès", "Produit ajouté avec succès");
                    handleRefresh();
                }
            } catch (Exception e) {
                showError("Erreur d'ajout", e.getMessage());
            }
        });
    }

    @FXML
    private void handleEditProduct() {
        Produit selectedProduct = productTable.getSelectionModel().getSelectedItem();

        if (selectedProduct == null) {
            showError("Aucune sélection", "Veuillez sélectionner un produit à modifier");
            return;
        }

        Dialog<Produit> dialog = createProductDialog("Modifier le produit", selectedProduct);

        Optional<Produit> result = dialog.showAndWait();
        result.ifPresent(produit -> {
            try {
                produit.setId(selectedProduct.getId());
                produit.setUtilisateurId(currentUser.getId());
                if (produitDAO.updateProduit(produit)) {
                    showInfo("Succès", "Produit modifié avec succès");
                    handleRefresh();
                }
            } catch (Exception e) {
                showError("Erreur de modification", e.getMessage());
            }
        });
    }

    @FXML
    private void handleDeleteProduct() {
        Produit selectedProduct = productTable.getSelectionModel().getSelectedItem();

        if (selectedProduct == null) {
            showError("Aucune sélection", "Veuillez sélectionner un produit à supprimer");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le produit");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer " + selectedProduct.getLibelle() + " ?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (produitDAO.deleteProduit(selectedProduct.getId())) {
                    showInfo("Succès", "Produit supprimé");
                    handleRefresh();
                }
            } catch (Exception e) {
                showError("Erreur", e.getMessage());
            }
        }
    }

    private Dialog<Produit> createProductDialog(String title, Produit produit) {
        Dialog<Produit> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(produit == null ? "Créer un nouveau produit" : "Modifier le produit");

        ButtonType saveButtonType = new ButtonType("Sauvegarder", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField libelleField = new TextField();
        TextField prixField = new TextField();
        TextField quantiteField = new TextField();

        if (produit != null) {
            libelleField.setText(produit.getLibelle());
            prixField.setText(String.valueOf(produit.getPrix()));
            quantiteField.setText(String.valueOf(produit.getQuantite()));
        }

        grid.add(new Label("Libellé:"), 0, 0);
        grid.add(libelleField, 1, 0);
        grid.add(new Label("Prix (€):"), 0, 1);
        grid.add(prixField, 1, 1);
        grid.add(new Label("Quantité:"), 0, 2);
        grid.add(quantiteField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String libelle = libelleField.getText();
                    double prix = Double.parseDouble(prixField.getText());
                    int quantite = Integer.parseInt(quantiteField.getText());

                    return new Produit(libelle, prix, quantite, currentUser.getId());
                } catch (NumberFormatException e) {
                    showError("Erreur de saisie", "Vérifiez les valeurs numériques");
                }
            }
            return null;
        });

        return dialog;
    }

    @FXML
    private void handleRefresh() {
        loadProducts();
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().deconnecter();
        try {
            Stage stage = (Stage) productTable.getScene().getWindow();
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