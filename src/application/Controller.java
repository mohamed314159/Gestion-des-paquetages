package application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Controller {
	
	// Variables pour stocker le contexte
	private String roleActuel;
	private Packages packageActuel;
	private Depot depotActuel;
	private Commandes commandeActuelle;
	
	//=============== depotId.fxml ===============
	@FXML
	private Label depotIdNomDepot;
	@FXML
	private Button depotIdbtnMod;
	@FXML
	private Button depotIdbtnAjpackage;
	@FXML
	private Button depotIdbtnEnable;
	@FXML 
	private TableColumn<Packages, Integer> depotIdTableColumnId;
	@FXML 
	private TableView<Packages> depotIdTableView;
	@FXML 
	private TableColumn<Packages, String> depotIdTableColumnNom;
	@FXML 
	private TableColumn<Packages, String> depotIdTableColumnDescription;
	@FXML 
	private TableColumn<Packages, Void> depotIdTableColumnFenetre;
	@FXML
	private Button depotIdBtnSuppr;

	//=============== depotListe.fxml ===============
	@FXML
	private TextField depotListeTxtRecherche;
	@FXML
	private Button depotListeBtnRechercher;
	@FXML
	private TableView<Depot> depotListeTblDepots; 
	@FXML
	private TableColumn<Depot, Integer> depotListeColId; 
	@FXML
	private TableColumn<Depot, String> depotListeColNom; 
	@FXML
	private TableColumn<Depot, Void> depotListeColLien; 
	@FXML
	private Button depotListeBtnAjouter;

	//=============== packageId.fxml ===============
	@FXML
	private Label packageLblNomPackage;
	@FXML
	private TableView<Commandes> packageTblCommandes; 
	@FXML
	private TableColumn<Commandes, Integer> packageColId; 
	@FXML
	private TableColumn<Commandes, String> packageColNom; 
	@FXML
	private TableColumn<Commandes, Void> packageColFenetre; 
	@FXML
	private Button packageBtnRetirer;

	//=============== packageIdAuteur.fxml (packageDetail) ===============
	@FXML
	private Label packageDetailLblNomPackage;
	@FXML
	private Button packageDetailBtnModifier;
	@FXML
	private Button packageDetailBtnAjouterCmd;
	@FXML
	private TableView<Commandes> packageDetailTblCommandes; 
	@FXML
	private TableColumn<Commandes, Integer> packageDetailColId; 
	@FXML
	private TableColumn<Commandes, String> packageDetailColNom; 
	@FXML
	private TableColumn<Commandes, Void> packageDetailColFenetre; 
	@FXML
	private TableColumn<Commandes, String> packageDetailColScript; 
	@FXML
	private Button packageDetailBtnSupprimer;

	//=============== packageListe.fxml ===============
	@FXML
	private Label accueilLblBienvenue;
	@FXML
	private Button accueilBtnNouveauPackage;
	@FXML
	private TableView<Packages> accueilTblPackages;
	@FXML
	private TableColumn<Packages, Integer> accueilColId;
	@FXML
	private TableColumn<Packages, String> accueilColNom;
	@FXML
	private TableColumn<Packages, String> accueilColDescription; 
	@FXML
	private TableColumn<Packages, Void> accueilColFenetre; 

	//=============== script.fxml (commande) ===============
	@FXML
	private Label commandeLblNomCommande;
	@FXML
	private TableView<Commandes> commandeTblCommandes; 
	@FXML
	private TableColumn<Commandes, Integer> commandeColId; 
	@FXML
	private TableColumn<Commandes, String> commandeColNom; 
	@FXML
	private Label commandeLblScript;
	@FXML
	private Button commandeBtnModifier;
	@FXML
	private Button commandeBtnSupprimer;

	//=============== depart.fxml ===============
	@FXML
	private Button auteur;
	@FXML
	private Button utilisateur;
	@FXML
	private Button administrateur;

	//========================================
	// INITIALISATION
	//========================================
	@FXML
	public void initialize() {
		// Détection de la page actuelle et initialisation appropriée
		if (auteur != null) {
			initDepart();
		} else if (accueilLblBienvenue != null) {
			initPackageListe();
		} else if (depotListeTblDepots != null) {
			initDepotListe();
		} else if (depotIdNomDepot != null) {
			initDepotId();
		} else if (packageDetailLblNomPackage != null) {
			initPackageDetail();
		} else if (packageLblNomPackage != null) {
			initPackageId();
		} else if (commandeLblNomCommande != null) {
			initCommande();
		}
	}

	//========================================
	// DEPART.FXML - Page d'accueil
	//========================================
	private void initDepart() {
		auteur.setOnAction(e -> {
			roleActuel = "auteur";
			naviguerVers("packageListe.fxml", "Mes Packages - Auteur");
		});
		
		utilisateur.setOnAction(e -> {
			roleActuel = "utilisateur";
			naviguerVers("depotListe.fxml", "Dépôts Disponibles - Utilisateur");
		});
		
		administrateur.setOnAction(e -> {
			roleActuel = "admin";
			naviguerVers("depotListe.fxml", "Gestion des Dépôts - Administrateur");
		});
	}

	//========================================
	// PACKAGELISTE.FXML - Liste des packages (Auteur)
	//========================================
	private void initPackageListe() {
		// Configuration de la TableView
		accueilColId.setCellValueFactory(new PropertyValueFactory<>("id"));
		accueilColNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
		accueilColDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
		
		// Colonne avec boutons "Ouvrir"
		accueilColFenetre.setCellFactory(param -> new TableCell<>() {
			private final Button btn = new Button("Ouvrir");
			{
				btn.setOnAction(e -> {
					Packages pkg = getTableView().getItems().get(getIndex());
					packageActuel = pkg;
					naviguerVers("packageDetail.fxml", "Détails du Package - " + pkg.getNom());
				});
			}
			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);
				setGraphic(empty ? null : btn);
			}
		});
		
		// Bouton nouveau package
		accueilBtnNouveauPackage.setOnAction(e -> ajouterNouveauPackage());
		
		// Charger les packages de l'auteur (sans dépôt)
		chargerPackagesAuteur();
	}

	private void chargerPackagesAuteur() {
		List<Packages> packages = GestionPackagesDB.getPackagesWithoutDepot();
		accueilTblPackages.setItems(FXCollections.observableArrayList(packages));
	}

	private void ajouterNouveauPackage() {
		// Dialog nom
		TextInputDialog dialogNom = new TextInputDialog();
		dialogNom.setTitle("Nouveau Package");
		dialogNom.setHeaderText("Créer un nouveau package");
		dialogNom.setContentText("Nom du package:");
		Optional<String> nomResult = dialogNom.showAndWait();
		if (!nomResult.isPresent() || nomResult.get().trim().isEmpty()) return;
		
		// Dialog description
		TextInputDialog dialogDesc = new TextInputDialog();
		dialogDesc.setTitle("Nouveau Package");
		dialogDesc.setContentText("Description:");
		Optional<String> descResult = dialogDesc.showAndWait();
		if (!descResult.isPresent()) return;
		
		// Dialog lien
		TextInputDialog dialogLien = new TextInputDialog();
		dialogLien.setTitle("Nouveau Package");
		dialogLien.setContentText("Lien:");
		Optional<String> lienResult = dialogLien.showAndWait();
		if (!lienResult.isPresent()) return;
		
		// Créer le package
		Packages pkg = new Packages(nomResult.get().trim(), descResult.get().trim(), lienResult.get().trim());
		GestionPackagesDB.addPackage(pkg, 0);
		chargerPackagesAuteur();
	}

	//========================================
	// PACKAGEDETAIL.FXML - Détails package (Auteur)
	//========================================
	private void initPackageDetail() {
		if (packageActuel == null) return;
		
		// Afficher le nom
		packageDetailLblNomPackage.setText(packageActuel.getNom());
		
		// Configuration TableView
		packageDetailColId.setCellValueFactory(new PropertyValueFactory<>("id"));
		packageDetailColNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
		packageDetailColScript.setCellValueFactory(new PropertyValueFactory<>("script"));
		
		// Colonne boutons commandes
		packageDetailColFenetre.setCellFactory(param -> new TableCell<>() {
			private final Button btn = new Button("Ouvrir");
			{
				btn.setOnAction(e -> {
					commandeActuelle = getTableView().getItems().get(getIndex());
					naviguerVers("commande.fxml", "Commande - " + commandeActuelle.getNom());
				});
			}
			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);
				setGraphic(empty ? null : btn);
			}
		});
		
		// Boutons actions
		packageDetailBtnModifier.setOnAction(e -> modifierPackage());
		packageDetailBtnAjouterCmd.setOnAction(e -> ajouterCommande());
		packageDetailBtnSupprimer.setOnAction(e -> supprimerPackage());
		
		chargerCommandesPackage();
	}

	private void chargerCommandesPackage() {
		List<Commandes> commandes = GestionCommandesDB.getCommandesByPackageId(packageActuel.getId());
		packageDetailTblCommandes.setItems(FXCollections.observableArrayList(commandes));
	}

	private void modifierPackage() {
		TextInputDialog dialog = new TextInputDialog(packageActuel.getNom());
		dialog.setTitle("Modifier Package");
		dialog.setContentText("Nouveau nom:");
		Optional<String> result = dialog.showAndWait();
		
		if (result.isPresent() && !result.get().trim().isEmpty()) {
			GestionPackagesDB.updatePackage(packageActuel.getId(), result.get().trim(), 
				packageActuel.getDescription(), packageActuel.getLien());
			packageActuel.setNom(result.get().trim());
			packageDetailLblNomPackage.setText(result.get().trim());
		}
	}

	private void ajouterCommande() {
		// Dialog nom
		TextInputDialog dialogNom = new TextInputDialog();
		dialogNom.setTitle("Nouvelle Commande");
		dialogNom.setContentText("Nom de la commande:");
		Optional<String> nomResult = dialogNom.showAndWait();
		if (!nomResult.isPresent() || nomResult.get().trim().isEmpty()) return;
		
		// Dialog script
		TextInputDialog dialogScript = new TextInputDialog();
		dialogScript.setTitle("Nouvelle Commande");
		dialogScript.setContentText("Script:");
		Optional<String> scriptResult = dialogScript.showAndWait();
		if (!scriptResult.isPresent()) return;
		
		// Créer la commande
		Commandes cmd = new Commandes(0, nomResult.get().trim(), scriptResult.get().trim());
		GestionCommandesDB.addCommande(cmd, packageActuel.getId());
		chargerCommandesPackage();
	}

	private void supprimerPackage() {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Confirmation");
		alert.setContentText("Supprimer ce package et toutes ses commandes ?");
		Optional<ButtonType> result = alert.showAndWait();
		
		if (result.isPresent() && result.get() == ButtonType.OK) {
			// Supprimer toutes les commandes d'abord
			List<Commandes> commandes = GestionCommandesDB.getCommandesByPackageId(packageActuel.getId());
			for (Commandes cmd : commandes) {
				GestionCommandesDB.deleteCommande(cmd.getId());
			}
			// Supprimer le package
			GestionPackagesDB.deletePackage(packageActuel.getId());
			naviguerVers("packageListe.fxml", "Mes Packages - Auteur");
		}
	}

	//========================================
	// DEPOTLISTE.FXML - Liste des dépôts (Utilisateur/Admin)
	//========================================
	private void initDepotListe() {
		// Configuration TableView
		depotListeColId.setCellValueFactory(new PropertyValueFactory<>("id"));
		depotListeColNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
		
		// Colonne avec boutons "Ouvrir"
		depotListeColLien.setCellFactory(param -> new TableCell<>() {
			private final Button btn = new Button("Ouvrir");
			{
				btn.setOnAction(e -> {
					depotActuel = getTableView().getItems().get(getIndex());
					naviguerVers("depot.fxml", "Dépôt - " + depotActuel.getNom());
				});
			}
			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);
				setGraphic(empty ? null : btn);
			}
		});
		
		// Gestion des privilèges
		if (roleActuel != null && roleActuel.equals("utilisateur")) {
			depotListeBtnAjouter.setVisible(false);
			depotListeBtnAjouter.setManaged(false);
		} else {
			depotListeBtnAjouter.setOnAction(e -> ajouterDepot());
		}
		
		// Recherche
		depotListeTxtRecherche.textProperty().addListener((obs, oldVal, newVal) -> rechercherDepots(newVal));
		
		chargerDepots();
	}

	private void chargerDepots() {
		List<Depot> depots = GestionDepotDB.getAllDepots();
		depotListeTblDepots.setItems(FXCollections.observableArrayList(depots));
	}

	private void rechercherDepots(String recherche) {
		List<Depot> tous = GestionDepotDB.getAllDepots();
		if (recherche == null || recherche.trim().isEmpty()) {
			depotListeTblDepots.setItems(FXCollections.observableArrayList(tous));
		} else {
			List<Depot> filtres = tous.stream()
				.filter(d -> d.getNom().toLowerCase().startsWith(recherche.toLowerCase()))
				.collect(Collectors.toList());
			depotListeTblDepots.setItems(FXCollections.observableArrayList(filtres));
		}
	}

	private void ajouterDepot() {
		// Dialog nom
		TextInputDialog dialogNom = new TextInputDialog();
		dialogNom.setTitle("Nouveau Dépôt");
		dialogNom.setContentText("Nom du dépôt:");
		Optional<String> nomResult = dialogNom.showAndWait();
		if (!nomResult.isPresent() || nomResult.get().trim().isEmpty()) return;
		
		// Dialog description
		TextInputDialog dialogDesc = new TextInputDialog();
		dialogDesc.setTitle("Nouveau Dépôt");
		dialogDesc.setContentText("Description:");
		Optional<String> descResult = dialogDesc.showAndWait();
		if (!descResult.isPresent()) return;
		
		// Dialog lien
		TextInputDialog dialogLien = new TextInputDialog();
		dialogLien.setTitle("Nouveau Dépôt");
		dialogLien.setContentText("Lien:");
		Optional<String> lienResult = dialogLien.showAndWait();
		if (!lienResult.isPresent()) return;
		
		// Créer le dépôt
		Depot depot = new Depot(nomResult.get().trim(), descResult.get().trim(), lienResult.get().trim());
		GestionDepotDB.addDepot(depot);
		chargerDepots();
	}

	//========================================
	// DEPOT.FXML - Détails dépôtaccueilBtnNouveauPackage
	//========================================
	private void initDepotId() {
		if (depotActuel == null) return;
		
		// Afficher le nom
		depotIdNomDepot.setText(depotActuel.getNom());
		
		// Configuration TableView
		depotIdTableColumnId.setCellValueFactory(new PropertyValueFactory<>("id"));
		depotIdTableColumnNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
		depotIdTableColumnDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
		
		// Colonne boutons packages
		depotIdTableColumnFenetre.setCellFactory(param -> new TableCell<>() {
			private final Button btn = new Button("Ouvrir");
			{
				btn.setOnAction(e -> {
					packageActuel = getTableView().getItems().get(getIndex());
					naviguerVers("package.fxml", "Package - " + packageActuel.getNom());
				});
			}
			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);
				setGraphic(empty ? null : btn);
			}
		});
		
		// Gestion des privilèges
		if (roleActuel != null && roleActuel.equals("utilisateur")) {
			depotIdbtnMod.setVisible(false);
			depotIdbtnMod.setManaged(false);
			depotIdbtnAjpackage.setVisible(false);
			depotIdbtnAjpackage.setManaged(false);
			depotIdbtnEnable.setVisible(false);
			depotIdbtnEnable.setManaged(false);
			depotIdBtnSuppr.setVisible(false);
			depotIdBtnSuppr.setManaged(false);
		} else {
			depotIdbtnMod.setOnAction(e -> modifierDepot());
			depotIdbtnAjpackage.setOnAction(e -> ajouterPackageAuDepot());
			depotIdBtnSuppr.setOnAction(e -> supprimerDepot());
		}
		
		chargerPackagesDepot();
	}

	private void chargerPackagesDepot() {
		List<Packages> packages = GestionPackagesDB.getPackagesByDepotId(depotActuel.getId());
		depotIdTableView.setItems(FXCollections.observableArrayList(packages));
	}

	private void modifierDepot() {
		TextInputDialog dialog = new TextInputDialog(depotActuel.getNom());
		dialog.setTitle("Modifier Dépôt");
		dialog.setContentText("Nouveau nom:");
		Optional<String> result = dialog.showAndWait();
		
		if (result.isPresent() && !result.get().trim().isEmpty()) {
			GestionDepotDB.updateDepot(depotActuel.getId(), result.get().trim(), 
				depotActuel.getDescription(), depotActuel.getLien());
			depotActuel.setNom(result.get().trim());
			depotIdNomDepot.setText(result.get().trim());
		}
	}

	private void ajouterPackageAuDepot() {
		// Récupérer les packages disponibles (sans dépôt)
		List<Packages> packagesDispos = GestionPackagesDB.getPackagesWithoutDepot();
		
		if (packagesDispos.isEmpty()) {
			Alert alert = new Alert(Alert.AlertType.INFORMATION);
			alert.setContentText("Aucun package disponible");
			alert.showAndWait();
			return;
		}
		
		// ChoiceDialog
		ChoiceDialog<Packages> dialog = new ChoiceDialog<>(packagesDispos.get(0), packagesDispos);
		dialog.setTitle("Ajouter un Package");
		dialog.setHeaderText("Sélectionner un package à ajouter");
		dialog.setContentText("Package:");
		
		Optional<Packages> result = dialog.showAndWait();
		if (result.isPresent()) {
			GestionPackagesDB.assignPackageToDepot(result.get().getId(), depotActuel.getId());
			chargerPackagesDepot();
		}
	}

	private void supprimerDepot() {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Confirmation");
		alert.setContentText("Supprimer ce dépôt ?");
		Optional<ButtonType> result = alert.showAndWait();
		
		if (result.isPresent() && result.get() == ButtonType.OK) {
			GestionDepotDB.deleteDepot(depotActuel.getId());
			naviguerVers("depotListe.fxml", "Gestion des Dépôts");
		}
	}

	//========================================
	// PACKAGE.FXML - Vue package (Utilisateur/Admin)
	//========================================
	private void initPackageId() {
		if (packageActuel == null) return;
		
		// Afficher le nom
		packageLblNomPackage.setText(packageActuel.getNom());
		
		// Configuration TableView
		packageColId.setCellValueFactory(new PropertyValueFactory<>("id"));
		packageColNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
		
		// Colonne boutons commandes
		packageColFenetre.setCellFactory(param -> new TableCell<>() {
			private final Button btn = new Button("Ouvrir");
			{
				btn.setOnAction(e -> {
					commandeActuelle = getTableView().getItems().get(getIndex());
					naviguerVers("commande.fxml", "Commande - " + commandeActuelle.getNom());
				});
			}
			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);
				setGraphic(empty ? null : btn);
			}
		});
		
		// Gestion des privilèges
		if (roleActuel != null && roleActuel.equals("utilisateur")) {
			packageBtnRetirer.setVisible(false);
			packageBtnRetirer.setManaged(false);
		} else {
			packageBtnRetirer.setOnAction(e -> retirerPackageDepot());
		}
		
		chargerCommandesPackageId();
	}

	private void chargerCommandesPackageId() {
		List<Commandes> commandes = GestionCommandesDB.getCommandesByPackageId(packageActuel.getId());
		packageTblCommandes.setItems(FXCollections.observableArrayList(commandes));
	}

	private void retirerPackageDepot() {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Confirmation");
		alert.setContentText("Retirer ce package du dépôt ?");
		Optional<ButtonType> result = alert.showAndWait();
		
		if (result.isPresent() && result.get() == ButtonType.OK) {
			GestionPackagesDB.removePackageFromDepot(packageActuel.getId());
			naviguerVers("depot.fxml", "Dépôt - " + depotActuel.getNom());
		}
	}

	//========================================
	// COMMANDE.FXML - Détails commande
	//========================================
	private void initCommande() {
		if (commandeActuelle == null) return;
		
		// Afficher les informations
		commandeLblNomCommande.setText(commandeActuelle.getNom());
		commandeLblScript.setText(commandeActuelle.getScript());
		
		// Configuration TableView (affichage simple)
		commandeColId.setCellValueFactory(new PropertyValueFactory<>("id"));
		commandeColNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
		
		ObservableList<Commandes> list = FXCollections.observableArrayList(commandeActuelle);
		commandeTblCommandes.setItems(list);
		
		// Gestion des privilèges
		if (roleActuel != null && roleActuel.equals("utilisateur")) {
			commandeBtnModifier.setVisible(false);
			commandeBtnModifier.setManaged(false);
			commandeBtnSupprimer.setVisible(false);
			commandeBtnSupprimer.setManaged(false);
		} else if (roleActuel != null && roleActuel.equals("auteur")) {
			commandeBtnModifier.setOnAction(e -> modifierCommande());
			commandeBtnSupprimer.setOnAction(e -> supprimerCommande());
		} else {
			commandeBtnModifier.setVisible(false);
			commandeBtnModifier.setManaged(false);
			commandeBtnSupprimer.setVisible(false);
			commandeBtnSupprimer.setManaged(false);
		}
	}

	private void modifierCommande() {
		// Dialog nom
		TextInputDialog dialogNom = new TextInputDialog(commandeActuelle.getNom());
		dialogNom.setTitle("Modifier Commande");
		dialogNom.setContentText("Nouveau nom:");
		Optional<String> nomResult = dialogNom.showAndWait();
		if (!nomResult.isPresent() || nomResult.get().trim().isEmpty()) return;
		
		// Dialog script
		TextInputDialog dialogScript = new TextInputDialog(commandeActuelle.getScript());
		dialogScript.setTitle("Modifier Commande");
		dialogScript.setContentText("Nouveau script:");
		Optional<String> scriptResult = dialogScript.showAndWait();
		if (!scriptResult.isPresent()) return;
		
		// Mettre à jour
		GestionCommandesDB.updateCommande(commandeActuelle.getId(), nomResult.get().trim(), 
			scriptResult.get().trim(), packageActuel.getId());
		commandeActuelle.setNom(nomResult.get().trim());
		commandeActuelle.setScript(scriptResult.get().trim());
		commandeLblNomCommande.setText(nomResult.get().trim());
		commandeLblScript.setText(scriptResult.get().trim());
	}

	private void supprimerCommande() {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Confirmation");
		alert.setContentText("Supprimer cette commande ?");
		Optional<ButtonType> result = alert.showAndWait();
		
		if (result.isPresent() && result.get() == ButtonType.OK) {
			GestionCommandesDB.deleteCommande(commandeActuelle.getId());
			naviguerVers("packageDetail.fxml", "Détails du Package - " + packageActuel.getNom());
		}
	}

	//========================================
	// NAVIGATION
	//========================================
	private void naviguerVers(String fxmlFile, String titre) {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
			Parent root = loader.load();
			
			// Récupérer le controller et transférer les données
			Controller controller = loader.getController();
			controller.roleActuel = this.roleActuel;
			controller.packageActuel = this.packageActuel;
			controller.depotActuel = this.depotActuel;
			controller.commandeActuelle = this.commandeActuelle;
			
			// Changer de scène
			Stage stage = getStageActuel();
			if (stage != null) {
				stage.setScene(new Scene(root));
				stage.setTitle(titre);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	private Stage getStageActuel() {
		if (auteur != null) return (Stage) auteur.getScene().getWindow();
		if (accueilBtnNouveauPackage != null) return (Stage) accueilBtnNouveauPackage.getScene().getWindow();
		if (depotListeTblDepots != null) return (Stage) depotListeTblDepots.getScene().getWindow();
		if (depotIdNomDepot != null) return (Stage) depotIdNomDepot.getScene().getWindow();
		if (packageDetailLblNomPackage != null) return (Stage) packageDetailLblNomPackage.getScene().getWindow();
		if (packageLblNomPackage != null) return (Stage) packageLblNomPackage.getScene().getWindow();
		if (commandeLblNomCommande != null) return (Stage) commandeLblNomCommande.getScene().getWindow();
		return null;
	}
}
/* 
 Si je clique sur auteur 
 la fenêtre packageListe celle qui contient le label "Bienvenue monsieur"
 tout les packages sont affichés dans la table view, chaque attribut dans sa table column (si des attributs n'ont pas leurs table column ils sont ignorés)

	si je clique sur 'nouveau package': un text input dialog s'ouvre dans lequel j'entre les informations relatifs à mon package, le package est ajouté dans la base de données
	Dans la table column 'fenêtre du package' je dois avoir un bouton spécifique pour chaque package listé
	si je clique sur ce bouton je suis emmené dans packageidauteur.fxml propre à ce package
	l'attribut 'nom' du package doit être affiché dans le label packageDetailLblNomPackage
	toutes les commandes sont affichées dans la table view, un bouton 'supprimer le package' en bas permettant de supprimer le package de la base de donnée et être redirigé dans la liste des packages de l'auteur
 	si je clique sur 'ajouter une commande' un text input dialog s'ouvre pour ajouter la commande dans le package 
 	si je clique sur modifier je peux changer le nom du package avec text input dialog
 	dans la table column fenetre d'execution commande un bouton propre à chaque commande est placé
 	si je clique sur un des bouton je suis emmené dans la fenêtre commande propre à la commande script.fxml
 	le nom et l'id sont affiché dans la table view en dessous des table columns respectifs
 	le script de la commande est affiché dans le label script de la commande
 	bouton 'supprimer la commande' pour enlever la commande de la bd et être redirigé vers la page du package
 	bouton 'modifier la commande' pour changer les attributs de la commande avec un text input dialog
 	bouton 'ajouter une commande' pour avoir un text input dialog pour ajouter la commande avec ces attributs (les mêmes attributs dans la bd sauf l'id est auto increment, et le package id se rempli automatiquement par le package auquel je me trouve)
 	
 	
 
 
 
 si je clique sur utilisateur
 la fenetre depot liste est ouverte, le bouton ajouterdepot et le bouton enable/disable sont cachés
 Je charge mes dépots dans la table view, chaque attribut (les attributs dans la bd) dans sa table column
 les dépots sont listés avec une barre de recherche, ex: lorsque je tape une combinaison de caractères comme "ad" tout les Noms de dépots qui commencent par cette combinaison de caractères "ad" sont affichés et les autres cachés
 chaque depot possède son propre bouton dans la table column 'fenêtre du dépot'
 si je clique sur ce bouton la page dépotId.fxml s'ouvre
tout les boutons sont cachés à part les boutons relatifs à chaque packages
lorsque je clique sur l'un des boutons des packages packageID.fxml s'ouvre sans le bouton 'retirer le package'
lorsque je clique sur un des bouton de la commande la page script.fxml s'ouvre sans les bouton de suppression et de modification
 
 
 
 
 si je clique sur administrateur
 la fenetre depot liste est ouverte, le bouton ajouterdepot et le bouton enable/disable ne sont pas cachés
 Je charge mes dépots dans la table view, chaque attribut (les attributs dans la bd) dans sa table column
 les dépots sont listés avec une barre de recherche, ex: lorsque je tape une combinaison de caractères comme "ad" tout les Noms de dépots qui commencent par cette combinaison de caractères "ad" sont affichés et les autres cachés
 chaque depot possède son propre bouton dans la table column 'fenêtre du dépot'
 si je clique sur ce bouton la page dépotId.fxml s'ouvre
	 le bouton 'ajouter un package' ouvre un text input dialog dans lequel je choisi entre les packages ajoutés par l'auteur, lorsqué je clique sur terminer le text input dialog se ferme, le package est ajouter dans la table view avec les autres packages du dépot
	 le bouton 'modifier' pour modifier les attribut du dépot via un text input dialog
	 le bouton 'supprimer le dépôt' pour supprimer le depot dans lequel je me trouve et être redirigé dans la page de recherche de dépot
 Chaque package possède son propre bouton dans la table column 'fenêtre du package' lorsque je clique sur ce bouton 
 de la même maniere que l'auteur la page packageId.fxml s'ouvre, 
 cette page ne contient pas les mêmes boutons que l'auteurs car pas les mêmes privileges
 je peux retirer le package du dépot avec le bouton retirer le package et être redirigé dans la page depotID, la colonne 'depotId' dans la base de données va être vide
 */
