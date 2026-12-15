package application;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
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

public class DepotListeController {

    @FXML
    private TextField depotListeTxtRecherche;

    @FXML
    private Button depotListeBtnRechercher;

    @FXML
    private Button depotListeBtnAjouter;

    @FXML
    private TableView<DepotTableData> depotListeTblDepots;

    @FXML
    private TableColumn<DepotTableData, Integer> depotListeColId;

    @FXML
    private TableColumn<DepotTableData, String> depotListeColNom;

    @FXML
    private TableColumn<DepotTableData, String> depotListeColLien;

    @FXML
    private TableColumn<DepotTableData, Void> depotListeColFenetre;

    private ObservableList<DepotTableData> depotsList = FXCollections.observableArrayList();
    private FilteredList<DepotTableData> filteredDepots;
    private String userRole; // "utilisateur" ou "administrateur"

    public void setUserRole(String role) {
        this.userRole = role;
        configurerInterface();
    }

    @FXML
    public void initialize() {
        // Configuration des colonnes
        depotListeColId.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        depotListeColNom.setCellValueFactory(cellData -> cellData.getValue().nomProperty());
        depotListeColLien.setCellValueFactory(cellData -> cellData.getValue().lienProperty());

        // Ajouter des boutons dans la colonne "Fenêtre du dépôt"
        depotListeColFenetre.setCellFactory(param -> new TableCell<>() {
            private final Button btnOuvrir = new Button("Ouvrir");

            {
                btnOuvrir.setOnAction(event -> {
                    DepotTableData depotData = getTableView().getItems().get(getIndex());
                    ouvrirDepotDetail(depotData.getId());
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

        // Action du bouton "Ajouter un dépôt"
        depotListeBtnAjouter.setOnAction(event -> ajouterDepot());

        // Charger les dépôts
        chargerDepots();

        // Configuration de la recherche
        filteredDepots = new FilteredList<>(depotsList, p -> true);
        depotListeTblDepots.setItems(filteredDepots);

        // Écouteur pour la barre de recherche
        depotListeTxtRecherche.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredDepots.setPredicate(depot -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                return depot.getNom().toLowerCase().startsWith(lowerCaseFilter);
            });
        });
    }

    private void configurerInterface() {
        if ("utilisateur".equals(userRole)) {
            // Cacher les boutons pour l'utilisateur
            depotListeBtnAjouter.setVisible(false);
            depotListeBtnAjouter.setManaged(false);
        } else if ("administrateur".equals(userRole)) {
            // Afficher tous les boutons pour l'administrateur
            depotListeBtnAjouter.setVisible(true);
            depotListeBtnAjouter.setManaged(true);
        }
    }

    private void chargerDepots() {
        depotsList.clear();
        List<Depot> depots = GestionDepotDB.getAllDepots();

        for (Depot depot : depots) {
            DepotTableData data = new DepotTableData(
                depot.getId(),
                depot.getNom(),
                depot.getLien()
            );
            depotsList.add(data);
        }
    }

    private void ajouterDepot() {
        Dialog<Depot> dialog = new Dialog<>();
        dialog.setTitle("Nouveau Dépôt");
        dialog.setHeaderText("Entrez les informations du nouveau dépôt");

        ButtonType btnOk = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField txtNom = new TextField();
        txtNom.setPromptText("Nom du dépôt");
        TextField txtDescription = new TextField();
        txtDescription.setPromptText("Description du dépôt");
        TextField txtLien = new TextField();
        txtLien.setPromptText("Lien du dépôt");

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(txtNom, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(txtDescription, 1, 1);
        grid.add(new Label("Lien:"), 0, 2);
        grid.add(txtLien, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnOk) {
                return new Depot(0, txtNom.getText(), txtDescription.getText(), txtLien.getText());
            }
            return null;
        });

        Optional<Depot> result = dialog.showAndWait();

        result.ifPresent(depot -> {
            if (depot.getNom().isEmpty()) {
                showAlert("Erreur", "Le nom du dépôt ne peut pas être vide.");
                return;
            }

            GestionDepotDB.addDepot(depot);
            chargerDepots();
            showAlert("Succès", "Dépôt ajouté avec succès.");
        });
    }

    private void ouvrirDepotDetail(int depotId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("depotId.fxml"));
            Parent root = loader.load();

            DepotIdController controller = loader.getController();
            controller.setDepotId(depotId, userRole);

            Stage stage = new Stage();
            stage.setTitle("Détails du Dépôt");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir les détails du dépôt.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class DepotTableData {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty nom;
        private final SimpleStringProperty lien;

        public DepotTableData(int id, String nom, String lien) {
            this.id = new SimpleIntegerProperty(id);
            this.nom = new SimpleStringProperty(nom);
            this.lien = new SimpleStringProperty(lien);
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

        public String getLien() {
            return lien.get();
        }

        public SimpleStringProperty lienProperty() {
            return lien;
        }
    }
}