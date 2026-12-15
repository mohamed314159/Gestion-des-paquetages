package application;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DepotIdController {

    @FXML
    private Label depotIdNomDepot;

    @FXML
    private Button depotIdbtnMod;

    @FXML
    private Button depotIdbtnAjpackage;

    @FXML
    private Button depotIdbtnEnable;

    @FXML
    private Button depotIdBtnSuppr;

    @FXML
    private TableView<PackageTableData> depotIdTableView;

    @FXML
    private TableColumn<PackageTableData, Integer> depotIdTableColumnId;

    @FXML
    private TableColumn<PackageTableData, String> depotIdTableColumnNom;

    @FXML
    private TableColumn<PackageTableData, String> depotIdTableColumnDescription;

    @FXML
    private TableColumn<PackageTableData, Void> depotIdTableColumnFenetre;

    private int depotId;
    private String userRole;
    private Depot currentDepot;
    private ObservableList<PackageTableData> packagesList = FXCollections.observableArrayList();

    public void setDepotId(int depotId, String userRole) {
        this.depotId = depotId;
        this.userRole = userRole;
        chargerDepot();
        configurerInterface();
    }

    @FXML
    public void initialize() {
        // Configuration des colonnes
        depotIdTableColumnId.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        depotIdTableColumnNom.setCellValueFactory(cellData -> cellData.getValue().nomProperty());
        depotIdTableColumnDescription.setCellValueFactory(cellData -> cellData.getValue().descriptionProperty());

        // Ajouter des boutons dans la colonne "Fenêtre package"
        depotIdTableColumnFenetre.setCellFactory(param -> new TableCell<>() {
            private final Button btnOuvrir = new Button("Ouvrir");

            {
                btnOuvrir.setOnAction(event -> {
                    PackageTableData pkgData = getTableView().getItems().get(getIndex());
                    ouvrirPackageDetail(pkgData.getId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btnOuvrir);
                }
            }
        });

        // Actions des boutons
        depotIdbtnAjpackage.setOnAction(event -> ajouterPackage());
        depotIdbtnMod.setOnAction(event -> modifierDepot());
        depotIdBtnSuppr.setOnAction(event -> supprimerDepot());
    }

    private void configurerInterface() {
        if ("utilisateur".equals(userRole)) {
            // Cacher tous les boutons sauf les boutons des packages
            depotIdbtnMod.setVisible(false);
            depotIdbtnMod.setManaged(false);
            depotIdbtnAjpackage.setVisible(false);
            depotIdbtnAjpackage.setManaged(false);
            depotIdbtnEnable.setVisible(false);
            depotIdbtnEnable.setManaged(false);
            depotIdBtnSuppr.setVisible(false);
            depotIdBtnSuppr.setManaged(false);
        } else if ("administrateur".equals(userRole)) {
            // Afficher tous les boutons pour l'administrateur
            depotIdbtnMod.setVisible(true);
            depotIdbtnMod.setManaged(true);
            depotIdbtnAjpackage.setVisible(true);
            depotIdbtnAjpackage.setManaged(true);
            depotIdbtnEnable.setVisible(true);
            depotIdbtnEnable.setManaged(true);
            depotIdBtnSuppr.setVisible(true);
            depotIdBtnSuppr.setManaged(true);
        }
    }

    private void chargerDepot() {
        currentDepot = GestionDepotDB.getDepotById(depotId);
        
        if (currentDepot != null) {
            depotIdNomDepot.setText(currentDepot.getNom());
            chargerPackages();
        } else {
            showAlert("Erreur", "Dépôt introuvable.");
        }
    }

    private void chargerPackages() {
        packagesList.clear();
        List<Packages> packages = GestionPackagesDB.getPackagesByDepotId(depotId);

        for (Packages pkg : packages) {
            PackageTableData data = new PackageTableData(
                pkg.getId(),
                pkg.getNom(),
                pkg.getDescription()
            );
            packagesList.add(data);
        }

        depotIdTableView.setItems(packagesList);
    }

    private void ajouterPackage() {
        // Récupérer les packages sans dépôt (créés par l'auteur)
        List<Packages> packagesDisponibles = GestionPackagesDB.getAllPackages().stream()
            .filter(pkg -> pkg.getCommandes() == null || GestionPackagesDB.getPackageById(pkg.getId()) != null)
            .collect(Collectors.toList());

        if (packagesDisponibles.isEmpty()) {
            showAlert("Information", "Aucun package disponible à ajouter.");
            return;
        }

        // Créer un dialog de choix
        ChoiceDialog<Packages> dialog = new ChoiceDialog<>(packagesDisponibles.get(0), packagesDisponibles);
        dialog.setTitle("Ajouter un Package");
        dialog.setHeaderText("Choisissez un package parmi ceux créés par les auteurs");
        dialog.setContentText("Package:");

        // Personnaliser l'affichage des packages
        dialog.getDialogPane().lookupButton(ButtonType.OK).setDisable(false);

        Optional<Packages> result = dialog.showAndWait();

        result.ifPresent(pkg -> {
            // Assigner le package au dépôt
            GestionPackagesDB.assignPackageToDepot(pkg.getId(), depotId);
            chargerPackages();
            showAlert("Succès", "Package ajouté au dépôt avec succès.");
        });
    }

    private void modifierDepot() {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Modifier le Dépôt");
        dialog.setHeaderText("Modifier les informations du dépôt");

        ButtonType btnOk = new ButtonType("Modifier", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField txtNom = new TextField(currentDepot.getNom());
        TextField txtDescription = new TextField(currentDepot.getDescription());
        TextField txtLien = new TextField(currentDepot.getLien());

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(txtNom, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(txtDescription, 1, 1);
        grid.add(new Label("Lien:"), 0, 2);
        grid.add(txtLien, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnOk) {
                return new String[]{txtNom.getText(), txtDescription.getText(), txtLien.getText()};
            }
            return null;
        });

        Optional<String[]> result = dialog.showAndWait();

        result.ifPresent(data -> {
            if (!data[0].isEmpty()) {
                GestionDepotDB.updateDepot(depotId, data[0], data[1], data[2]);
                currentDepot.setNom(data[0]);
                currentDepot.setDescription(data[1]);
                currentDepot.setLien(data[2]);
                depotIdNomDepot.setText(data[0]);
                showAlert("Succès", "Dépôt modifié avec succès.");
            }
        });
    }

    private void supprimerDepot() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le dépôt");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer ce dépôt ?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            GestionDepotDB.deleteDepot(depotId);
            showAlert("Succès", "Dépôt supprimé avec succès.");
            retournerListeDepots();
        }
    }

    private void ouvrirPackageDetail(int packageId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("packageId.fxml"));
            Parent root = loader.load();

            PackageIdController controller = loader.getController();
            controller.setPackageId(packageId, userRole, depotId);

            Stage stage = new Stage();
            stage.setTitle("Détails du Package");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir les détails du package.");
        }
    }

    private void retournerListeDepots() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DepotListe.fxml"));
            Parent root = loader.load();

            DepotListeController controller = loader.getController();
            controller.setUserRole(userRole);

            Stage stage = (Stage) depotIdNomDepot.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner à la liste des dépôts.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class PackageTableData {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty nom;
        private final SimpleStringProperty description;

        public PackageTableData(int id, String nom, String description) {
            this.id = new SimpleIntegerProperty(id);
            this.nom = new SimpleStringProperty(nom);
            this.description = new SimpleStringProperty(description);
        }

        public int getId() {
            return id.get();
        }

        public SimpleIntegerProperty idProperty() {
            return id;
        }

        public String getNom() {
            return nom.get();
        }

        public SimpleStringProperty nomProperty() {
            return nom;
        }

        public String getDescription() {
            return description.get();
        }

        public SimpleStringProperty descriptionProperty() {
            return description;
        }
    }
}