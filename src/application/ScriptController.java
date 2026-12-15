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
import java.util.Optional;

public class ScriptController {

    @FXML
    private Label commandeLblNomCommande;

    @FXML
    private TableView<CommandeTableData> commandeTblCommandes;

    @FXML
    private TableColumn<CommandeTableData, Integer> commandeColId;

    @FXML
    private TableColumn<CommandeTableData, String> commandeColNom;

    @FXML
    private Label commandeLblScript;

    @FXML
    private Button commandeBtnModifier;

    @FXML
    private Button commandeBtnSupprimer;

    private int commandeId;
    private int packageId;
    private String userRole;
    private Commandes currentCommande;
    private ObservableList<CommandeTableData> commandesList = FXCollections.observableArrayList();

    public void setCommandeId(int commandeId, int packageId) {
        this.commandeId = commandeId;
        this.packageId = packageId;
        this.userRole = "auteur"; // Par défaut pour l'auteur
        chargerCommande();
        configurerInterface();
    }

    public void setCommandeId(int commandeId, int packageId, String userRole) {
        this.commandeId = commandeId;
        this.packageId = packageId;
        this.userRole = userRole;
        chargerCommande();
        configurerInterface();
    }

    @FXML
    public void initialize() {
        // Configuration des colonnes
        commandeColId.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        commandeColNom.setCellValueFactory(cellData -> cellData.getValue().nomProperty());

        // Actions des boutons
        commandeBtnModifier.setOnAction(event -> modifierCommande());
        commandeBtnSupprimer.setOnAction(event -> supprimerCommande());
    }

    private void configurerInterface() {
        if ("utilisateur".equals(userRole) || "administrateur".equals(userRole)) {
            // Cacher les boutons pour les utilisateurs et administrateurs
            commandeBtnModifier.setVisible(false);
            commandeBtnModifier.setManaged(false);
            commandeBtnSupprimer.setVisible(false);
            commandeBtnSupprimer.setManaged(false);
        } else {
            // Afficher les boutons pour l'auteur
            commandeBtnModifier.setVisible(true);
            commandeBtnModifier.setManaged(true);
            commandeBtnSupprimer.setVisible(true);
            commandeBtnSupprimer.setManaged(true);
        }
    }

    private void chargerCommande() {
        currentCommande = GestionCommandesDB.getCommandeById(commandeId);
        
        if (currentCommande != null) {
            commandeLblNomCommande.setText("Nom: " + currentCommande.getNom());
            commandeLblScript.setText("Script:\n" + currentCommande.getScript());
            
            // Afficher la commande dans la table
            commandesList.clear();
            CommandeTableData data = new CommandeTableData(
                currentCommande.getId(),
                currentCommande.getNom()
            );
            commandesList.add(data);
            commandeTblCommandes.setItems(commandesList);
        } else {
            showAlert("Erreur", "Commande introuvable.");
        }
    }

    private void modifierCommande() {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Modifier la Commande");
        dialog.setHeaderText("Modifier les informations de la commande");

        ButtonType btnOk = new ButtonType("Modifier", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField txtNom = new TextField(currentCommande.getNom());
        txtNom.setPromptText("Nom de la commande");
        TextArea txtScript = new TextArea(currentCommande.getScript());
        txtScript.setPromptText("Script de la commande");
        txtScript.setPrefRowCount(10);

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(txtNom, 1, 0);
        grid.add(new Label("Script:"), 0, 1);
        grid.add(txtScript, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnOk) {
                return new String[]{txtNom.getText(), txtScript.getText()};
            }
            return null;
        });

        Optional<String[]> result = dialog.showAndWait();

        result.ifPresent(data -> {
            if (!data[0].isEmpty()) {
                GestionCommandesDB.updateCommande(commandeId, data[0], data[1], packageId);
                currentCommande.setNom(data[0]);
                currentCommande.setScript(data[1]);
                chargerCommande();
                showAlert("Succès", "Commande modifiée avec succès.");
            } else {
                showAlert("Erreur", "Le nom de la commande ne peut pas être vide.");
            }
        });
    }

    private void supprimerCommande() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la commande");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer cette commande ?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            GestionCommandesDB.deleteCommande(commandeId);
            showAlert("Succès", "Commande supprimée avec succès.");
            retournerPagePackage();
        }
    }

    private void retournerPagePackage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("packageidauteur.fxml"));
            Parent root = loader.load();

            PackageIdAuteurController controller = loader.getController();
            controller.setPackageId(packageId);

            Stage stage = (Stage) commandeLblNomCommande.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner à la page du package.");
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