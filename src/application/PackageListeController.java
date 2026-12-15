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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.DoubleSummaryStatistics;

public class PackageListeController {

    @FXML
    private Label accueilLblBienvenue;

    @FXML
    private Button accueilBtnNouveauPackage;

    @FXML
    private TextField txtRecherche;

    @FXML
    private Button btnRechercher;

    @FXML
    private ComboBox<String> comboTri;

    @FXML
    private Button btnAppliquerTri;

    @FXML
    private TableView<PackageTableData> accueilTblPackages;

    @FXML
    private TableColumn<PackageTableData, Integer> accueilColId;

    @FXML
    private TableColumn<PackageTableData, String> accueilColNom;

    @FXML
    private TableColumn<PackageTableData, String> accueilColDescription;

    @FXML
    private TableColumn<PackageTableData, Integer> accueilColNbCommandes;

    @FXML
    private TableColumn<PackageTableData, Void> accueilColFenetre;

    @FXML
    private Button btnExporter;

    @FXML
    private Button btnSauvegarder;

    @FXML
    private Button btnCharger;

    @FXML
    private Button btnRapport;

    @FXML
    private Button btnStatistiques;

    @FXML
    private Label lblInfo;

    private ObservableList<PackageTableData> packagesList = FXCollections.observableArrayList();
    private List<Packages> tousLesPackages;

    @FXML
    public void initialize() {
        // Configuration du label de bienvenue
        accueilLblBienvenue.setText("Bienvenue monsieur ...");

        // Configuration des colonnes
        accueilColId.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        accueilColNom.setCellValueFactory(cellData -> cellData.getValue().nomProperty());
        accueilColDescription.setCellValueFactory(cellData -> cellData.getValue().descriptionProperty());
        accueilColNbCommandes.setCellValueFactory(cellData -> cellData.getValue().nbCommandesProperty().asObject());

        // Ajouter des boutons dans la colonne "Fenêtre du package"
        accueilColFenetre.setCellFactory(param -> new TableCell<>() {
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

        // Configuration du ComboBox de tri
        comboTri.setItems(FXCollections.observableArrayList(
            "Nom (A-Z)",
            "Nom (Z-A)",
            "Nombre de commandes (croissant)",
            "Nombre de commandes (décroissant)",
            "ID (croissant)",
            "ID (décroissant)"
        ));

        // Actions des boutons
        accueilBtnNouveauPackage.setOnAction(event -> ajouterNouveauPackage());
        btnRechercher.setOnAction(event -> rechercherPackages());
        btnAppliquerTri.setOnAction(event -> trierPackages());
        btnExporter.setOnAction(event -> exporterPackages());
        btnSauvegarder.setOnAction(event -> sauvegarderPackages());
        btnCharger.setOnAction(event -> chargerPackages());
        btnRapport.setOnAction(event -> genererRapport());
        btnStatistiques.setOnAction(event -> afficherStatistiques());

        // Recherche en temps réel
        txtRecherche.textProperty().addListener((observable, oldValue, newValue) -> {
            rechercherPackagesTempsReel(newValue);
        });

        // Charger les packages depuis la base de données
        chargerPackagesDepuisDB();
        
        // Log
        GestionFichiers.ecrireLog("Interface Auteur - Packages chargés");
    }

    private void chargerPackagesDepuisDB() {
        // Utiliser le chargement asynchrone
        GestionTaches.chargerPackagesAsync().thenAccept(packages -> {
            javafx.application.Platform.runLater(() -> {
                tousLesPackages = packages;
                afficherPackages(packages);
                mettreAJourInfo("Packages chargés: " + packages.size());
            });
        }).exceptionally(ex -> {
            javafx.application.Platform.runLater(() -> {
                showAlert("Erreur", "Erreur lors du chargement des packages: " + ex.getMessage());
            });
            return null;
        });
    }

    private void afficherPackages(List<Packages> packages) {
        packagesList.clear();
        for (Packages pkg : packages) {
            int nbCommandes = (pkg.getCommandes() != null) ? pkg.getCommandes().size() : 0;
            PackageTableData data = new PackageTableData(
                pkg.getId(),
                pkg.getNom(),
                pkg.getDescription(),
                nbCommandes
            );
            packagesList.add(data);
        }
        accueilTblPackages.setItems(packagesList);
    }

    private void rechercherPackagesTempsReel(String recherche) {
        if (tousLesPackages == null) return;
        
        if (recherche == null || recherche.isEmpty()) {
            afficherPackages(tousLesPackages);
        } else {
            List<Packages> resultats = UtilitaireStream.filtrerPackagesParNom(tousLesPackages, recherche);
            afficherPackages(resultats);
            mettreAJourInfo("Résultats: " + resultats.size() + " package(s)");
        }
    }

    private void rechercherPackages() {
        String recherche = txtRecherche.getText();
        rechercherPackagesTempsReel(recherche);
        GestionFichiers.ecrireLog("Recherche effectuée: " + recherche);
    }

    private void trierPackages() {
        String triSelectionne = comboTri.getValue();
        if (triSelectionne == null || tousLesPackages == null) {
            showAlert("Attention", "Veuillez sélectionner un critère de tri.");
            return;
        }

        List<Packages> packagesTries;
        
        switch (triSelectionne) {
            case "Nom (A-Z)":
                packagesTries = UtilitaireStream.trierPackagesParNom(tousLesPackages);
                break;
            case "Nom (Z-A)":
                packagesTries = UtilitaireStream.trierPackagesParNom(tousLesPackages);
                java.util.Collections.reverse(packagesTries);
                break;
            case "Nombre de commandes (croissant)":
                packagesTries = UtilitaireStream.trierPackagesParNombreCommandes(tousLesPackages);
                java.util.Collections.reverse(packagesTries);
                break;
            case "Nombre de commandes (décroissant)":
                packagesTries = UtilitaireStream.trierPackagesParNombreCommandes(tousLesPackages);
                break;
            case "ID (croissant)":
                packagesTries = tousLesPackages.stream()
                    .sorted(java.util.Comparator.comparingInt(Packages::getId))
                    .collect(java.util.stream.Collectors.toList());
                break;
            case "ID (décroissant)":
                packagesTries = tousLesPackages.stream()
                    .sorted(java.util.Comparator.comparingInt(Packages::getId).reversed())
                    .collect(java.util.stream.Collectors.toList());
                break;
            default:
                packagesTries = tousLesPackages;
        }
        
        afficherPackages(packagesTries);
        mettreAJourInfo("Tri appliqué: " + triSelectionne);
        GestionFichiers.ecrireLog("Tri appliqué: " + triSelectionne);
    }

    private void ajouterNouveauPackage() {
        Dialog<Packages> dialog = new Dialog<>();
        dialog.setTitle("Nouveau Package");
        dialog.setHeaderText("Entrez les informations du nouveau package");

        ButtonType btnOk = new ButtonType("Ajouter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnOk, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField txtNom = new TextField();
        txtNom.setPromptText("Nom du package");
        TextField txtDescription = new TextField();
        txtDescription.setPromptText("Description du package");
        TextField txtLien = new TextField();
        txtLien.setPromptText("Lien du package");

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(txtNom, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(txtDescription, 1, 1);
        grid.add(new Label("Lien:"), 0, 2);
        grid.add(txtLien, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnOk) {
                return new Packages(0, txtNom.getText(), txtDescription.getText(), txtLien.getText());
            }
            return null;
        });

        Optional<Packages> result = dialog.showAndWait();

        result.ifPresent(pkg -> {
            if (pkg.getNom().isEmpty()) {
                showAlert("Erreur", "Le nom du package ne peut pas être vide.");
                return;
            }

            GestionPackagesDB.addPackage(pkg, 0);
            chargerPackagesDepuisDB();
            mettreAJourInfo("Package ajouté: " + pkg.getNom());
            GestionFichiers.ecrireLog("Package ajouté: " + pkg.getNom());
            showAlert("Succès", "Package ajouté avec succès.");
        });
    }

    private void exporterPackages() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String nomFichier = "export_packages_" + timestamp;
        
        if (tousLesPackages != null && !tousLesPackages.isEmpty()) {
            GestionTaches.exporterPackagesAsync(tousLesPackages, nomFichier);
            mettreAJourInfo("Export en cours: " + nomFichier + ".csv");
            showAlert("Export", "Export CSV en cours en arrière-plan...\nFichier: exports/" + nomFichier + ".csv");
            GestionFichiers.ecrireLog("Export CSV lancé: " + nomFichier);
        } else {
            showAlert("Erreur", "Aucun package à exporter.");
        }
    }

    private void sauvegarderPackages() {
        TextInputDialog dialog = new TextInputDialog("sauvegarde_packages");
        dialog.setTitle("Sauvegarder");
        dialog.setHeaderText("Sauvegarder les packages");
        dialog.setContentText("Nom du fichier:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(nomFichier -> {
            if (tousLesPackages != null && !tousLesPackages.isEmpty()) {
                GestionFichiers.sauvegarderPackages(tousLesPackages, nomFichier);
                mettreAJourInfo("Sauvegarde effectuée: " + nomFichier);
                showAlert("Succès", "Packages sauvegardés dans: sauvegardes/" + nomFichier + ".txt");
                GestionFichiers.ecrireLog("Sauvegarde manuelle: " + nomFichier);
            }
        });
    }

    private void chargerPackages() {
        TextInputDialog dialog = new TextInputDialog("sauvegarde_packages");
        dialog.setTitle("Charger");
        dialog.setHeaderText("Charger des packages depuis un fichier");
        dialog.setContentText("Nom du fichier:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(nomFichier -> {
            List<Packages> packagesCharges = GestionFichiers.chargerPackages(nomFichier);
            if (!packagesCharges.isEmpty()) {
                tousLesPackages = packagesCharges;
                afficherPackages(packagesCharges);
                mettreAJourInfo("Packages chargés: " + packagesCharges.size());
                showAlert("Succès", packagesCharges.size() + " package(s) chargé(s) depuis: sauvegardes/" + nomFichier + ".txt");
                GestionFichiers.ecrireLog("Packages chargés depuis fichier: " + nomFichier);
            } else {
                showAlert("Erreur", "Aucun package trouvé ou fichier inexistant.");
            }
        });
    }

    private void genererRapport() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String nomFichier = "rapport_" + timestamp;
        
        if (tousLesPackages != null && !tousLesPackages.isEmpty()) {
            GestionTaches.genererRapportAsync(tousLesPackages, nomFichier);
            mettreAJourInfo("Génération du rapport en cours...");
            showAlert("Rapport", "Génération du rapport en cours...\nFichier: exports/" + nomFichier + "_rapport.txt");
            GestionFichiers.ecrireLog("Rapport généré: " + nomFichier);
        } else {
            showAlert("Erreur", "Aucun package à analyser.");
        }
    }

    private void afficherStatistiques() {
        if (tousLesPackages == null || tousLesPackages.isEmpty()) {
            showAlert("Erreur", "Aucun package à analyser.");
            return;
        }

        // Calculer les statistiques avec Lambda & Streams
        long totalCommandes = UtilitaireStream.compterTotalCommandes(tousLesPackages);
        DoubleSummaryStatistics stats = UtilitaireStream.statistiquesCommandes(tousLesPackages);
        Packages pkgMax = UtilitaireStream.packageAvecPlusDeCommandes(tousLesPackages);
        
        StringBuilder message = new StringBuilder();
        message.append("=== STATISTIQUES ===\n\n");
        message.append("Nombre total de packages: ").append(tousLesPackages.size()).append("\n");
        message.append("Nombre total de commandes: ").append(totalCommandes).append("\n\n");
        message.append("Commandes par package:\n");
        message.append("  - Moyenne: ").append(String.format("%.2f", stats.getAverage())).append("\n");
        message.append("  - Minimum: ").append((int)stats.getMin()).append("\n");
        message.append("  - Maximum: ").append((int)stats.getMax()).append("\n\n");
        
        if (pkgMax != null) {
            message.append("Package avec le plus de commandes:\n");
            message.append("  - Nom: ").append(pkgMax.getNom()).append("\n");
            message.append("  - Commandes: ").append(pkgMax.getCommandes().size()).append("\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Statistiques");
        alert.setHeaderText("Statistiques des Packages");
        alert.setContentText(message.toString());
        alert.getDialogPane().setPrefWidth(400);
        alert.showAndWait();
        
        GestionFichiers.ecrireLog("Statistiques consultées");
    }

    private void ouvrirPackageDetail(int packageId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("packageidauteur.fxml"));
            Parent root = loader.load();

            PackageIdAuteurController controller = loader.getController();
            controller.setPackageId(packageId);

            Stage stage = new Stage();
            stage.setTitle("Détails du Package");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir les détails du package.");
            GestionFichiers.ecrireLog("ERREUR - Ouverture package ID " + packageId + ": " + e.getMessage());
        }
    }

    private void mettreAJourInfo(String message) {
        lblInfo.setText(message);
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
        private final SimpleIntegerProperty nbCommandes;

        public PackageTableData(int id, String nom, String description, int nbCommandes) {
            this.id = new SimpleIntegerProperty(id);
            this.nom = new SimpleStringProperty(nom);
            this.description = new SimpleStringProperty(description);
            this.nbCommandes = new SimpleIntegerProperty(nbCommandes);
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

        public int getNbCommandes() {
            return nbCommandes.get();
        }

        public SimpleIntegerProperty nbCommandesProperty() {
            return nbCommandes;
        }
    }
}