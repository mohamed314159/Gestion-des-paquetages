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
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class PackageIdController {

    @FXML
    private Label packageLblNomPackage;

    @FXML
    private Button packageBtnRetirer;

    @FXML
    private TableView<CommandeTableData> packageTblCommandes;

    @FXML
    private TableColumn<CommandeTableData, Integer> packageColId;

    @FXML
    private TableColumn<CommandeTableData, String> packageColNom;

    @FXML
    private TableColumn<CommandeTableData, Void> packageColFenetre;

    private int packageId;
    private String userRole;
    private int depotId;
    private Packages currentPackage;
    private ObservableList<CommandeTableData> commandesList = FXCollections.observableArrayList();

    public void setPackageId(int packageId, String userRole, int depotId) {
        this.packageId = packageId;
        this.userRole = userRole;
        this.depotId = depotId;
        chargerPackage();
        configurerInterface();
    }

    @FXML
    public void initialize() {
        // Configuration des colonnes
        packageColId.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        packageColNom.setCellValueFactory(cellData -> cellData.getValue().nomProperty());

        // Ajouter des boutons dans la colonne "Fenêtre d'exécution"
        packageColFenetre.setCellFactory(param -> new TableCell<>() {
            private final Button btnOuvrir = new Button("Exécuter");

            {
                btnOuvrir.setOnAction(event -> {
                    CommandeTableData cmdData = getTableView().getItems().get(getIndex());
                    ouvrirCommandeScript(cmdData.getId());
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

        // Action du bouton retirer
        packageBtnRetirer.setOnAction(event -> retirerPackage());
    }

    private void configurerInterface() {
        if ("utilisateur".equals(userRole)) {
            // Cacher le bouton retirer pour l'utilisateur
            packageBtnRetirer.setVisible(false);
            packageBtnRetirer.setManaged(false);
        } else if ("administrateur".equals(userRole)) {
            // Afficher le bouton retirer pour l'administrateur
            packageBtnRetirer.setVisible(true);
            packageBtnRetirer.setManaged(true);
        }
    }

    private void chargerPackage() {
        currentPackage = GestionPackagesDB.getPackageById(packageId);
        
        if (currentPackage != null) {
            packageLblNomPackage.setText(currentPackage.getNom());
            chargerCommandes();
        } else {
            showAlert("Erreur", "Package introuvable.");
        }
    }

    private void chargerCommandes() {
        commandesList.clear();
        List<Commandes> commandes = GestionCommandesDB.getCommandesByPackageId(packageId);

        for (Commandes cmd : commandes) {
            CommandeTableData data = new CommandeTableData(cmd.getId(), cmd.getNom());
            commandesList.add(data);
        }

        packageTblCommandes.setItems(commandesList);
    }

    private void retirerPackage() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Retirer le package du dépôt");
        alert.setContentText("Êtes-vous sûr de vouloir retirer ce package du dépôt ?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Retirer le package du dépôt (mettre depotId à null)
            GestionPackagesDB.removePackageFromDepot(packageId);
            showAlert("Succès", "Package retiré du dépôt avec succès.");
            retournerDepotDetail();
        }
    }

    private void ouvrirCommandeScript(int commandeId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("script.fxml"));
            Parent root = loader.load();

            ScriptController controller = loader.getController();
            controller.setCommandeId(commandeId, packageId, userRole);

            Stage stage = new Stage();
            stage.setTitle("Script de la Commande");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le script de la commande.");
        }
    }

    private void retournerDepotDetail() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("depotId.fxml"));
            Parent root = loader.load();

            DepotIdController controller = loader.getController();
            controller.setDepotId(depotId, userRole);

            Stage stage = (Stage) packageLblNomPackage.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner au dépôt.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class CommandeTableData {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty nom;

        public CommandeTableData(int id, String nom) {
            this.id = new SimpleIntegerProperty(id);
            this.nom = new SimpleStringProperty(nom);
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
    }
}