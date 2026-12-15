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

public class PackageIdAuteurController {

    @FXML
    private Label packageDetailLblNomPackage;

    @FXML
    private Button packageDetailBtnAjouterCmd;

    @FXML
    private Button packageDetailBtnModifier;

    @FXML
    private Button packageDetailBtnSupprimer;

    @FXML
    private TableView<CommandeTableData> packageDetailTblCommandes;

    @FXML
    private TableColumn<CommandeTableData, Integer> packageDetailColId;

    @FXML
    private TableColumn<CommandeTableData, String> packageDetailColNom;

    @FXML
    private TableColumn<CommandeTableData, Void> packageDetailColFenetre;

    @FXML
    private TableColumn<CommandeTableData, String> packageDetailColScript;

    private int packageId;
    private Packages currentPackage;
    private ObservableList<CommandeTableData> commandesList = FXCollections.observableArrayList();

    public void setPackageId(int packageId) {
        this.packageId = packageId;
        chargerPackage();
    }

    @FXML
    public void initialize() {
        // Configuration des colonnes
        packageDetailColId.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        packageDetailColNom.setCellValueFactory(cellData -> cellData.getValue().nomProperty());
        packageDetailColScript.setCellValueFactory(cellData -> cellData.getValue().scriptProperty());

        // Ajouter des boutons dans la colonne "Fenêtre d'exécution"
        packageDetailColFenetre.setCellFactory(param -> new TableCell<>() {
            private final Button btnOuvrir = new Button("Ouvrir");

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

        // Actions des boutons
        packageDetailBtnAjouterCmd.setOnAction(event -> ajouterCommande());
        packageDetailBtnModifier.setOnAction(event -> modifierPackage());
        packageDetailBtnSupprimer.setOnAction(event -> supprimerPackage());
    }

    private void chargerPackage() {
        currentPackage = GestionPackagesDB.getPackageById(packageId);
        
        if (currentPackage != null) {
            packageDetailLblNomPackage.setText(currentPackage.getNom());
            chargerCommandes();
        } else {
            showAlert("Erreur", "Package introuvable.");
        }
    }

    private void chargerCommandes() {
        commandesList.clear();
        List<Commandes> commandes = GestionCommandesDB.getCommandesByPackageId(packageId);

        for (Commandes cmd : commandes) {
            CommandeTableData data = new CommandeTableData(
                cmd.getId(), 
                cmd.getNom(), 
                cmd.getScript()
            );
            commandesList.add(data);
        }

        packageDetailTblCommandes.setItems(commandesList);
    }

    private void ajouterCommande() {
        Dialog<Commandes> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle Commande");
        dialog.setHeaderText("Entrez les informations de la nouvelle commande");

        ButtonType btnOk = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField txtNom = new TextField();
        txtNom.setPromptText("Nom de la commande");
        TextArea txtScript = new TextArea();
        txtScript.setPromptText("Script de la commande");
        txtScript.setPrefRowCount(5);

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(txtNom, 1, 0);
        grid.add(new Label("Script:"), 0, 1);
        grid.add(txtScript, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnOk) {
                return new Commandes(0, txtNom.getText(), txtScript.getText());
            }
            return null;
        });

        Optional<Commandes> result = dialog.showAndWait();

        result.ifPresent(cmd -> {
            if (cmd.getNom().isEmpty()) {
                showAlert("Erreur", "Le nom de la commande ne peut pas être vide.");
                return;
            }

            GestionCommandesDB.addCommande(cmd, packageId);
            chargerCommandes();
            showAlert("Succès", "Commande ajoutée avec succès.");
        });
    }

    private void modifierPackage() {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Modifier le Package");
        dialog.setHeaderText("Modifier les informations du package");

        ButtonType btnOk = new ButtonType("Modifier", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField txtNom = new TextField(currentPackage.getNom());
        TextField txtDescription = new TextField(currentPackage.getDescription());
        TextField txtLien = new TextField(currentPackage.getLien());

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
                GestionPackagesDB.updatePackage(packageId, data[0], data[1], data[2]);
                currentPackage.setNom(data[0]);
                currentPackage.setDescription(data[1]);
                currentPackage.setLien(data[2]);
                packageDetailLblNomPackage.setText(data[0]);
                showAlert("Succès", "Package modifié avec succès.");
            }
        });
    }

    private void supprimerPackage() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le package");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer ce package et toutes ses commandes ?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            GestionPackagesDB.deletePackage(packageId);
            showAlert("Succès", "Package supprimé avec succès.");
            
            // Retourner à la liste des packages
            retournerListePackages();
        }
    }

    private void ouvrirCommandeScript(int commandeId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("script.fxml"));
            Parent root = loader.load();

            ScriptController controller = loader.getController();
            controller.setCommandeId(commandeId, packageId);

            Stage stage = new Stage();
            stage.setTitle("Script de la Commande");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le script de la commande.");
        }
    }

    private void retournerListePackages() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("packageListe.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) packageDetailLblNomPackage.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner à la liste des packages.");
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
        private final SimpleStringProperty script;

        public CommandeTableData(int id, String nom, String script) {
            this.id = new SimpleIntegerProperty(id);
            this.nom = new SimpleStringProperty(nom);
            this.script = new SimpleStringProperty(script);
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

        public String getScript() {
            return script.get();
        }

        public SimpleStringProperty scriptProperty() {
            return script;
        }
    }
}