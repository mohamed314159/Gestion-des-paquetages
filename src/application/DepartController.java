package application;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import java.io.IOException;

public class DepartController {

    @FXML
    private Button auteur;

    @FXML
    private Button utilisateur;

    @FXML
    private Button administrateur;

    @FXML
    public void initialize() {
        auteur.setOnAction(event -> ouvrirFenetreAuteur());
        utilisateur.setOnAction(event -> ouvrirFenetreDepot("utilisateur"));
        administrateur.setOnAction(event -> ouvrirFenetreDepot("administrateur"));
    }

    private void ouvrirFenetreAuteur() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("packageListe.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Auteur");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de packageListe.fxml");
        }
    }

    private void ouvrirFenetreDepot(String role) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DepotListe.fxml"));
            Parent root = loader.load();

            // Récupérer le contrôleur APRÈS avoir chargé le FXML
            DepotListeController controller = loader.getController();
            if (controller != null) {
                controller.setUserRole(role);
            } else {
                System.err.println("Erreur: Le contrôleur est null!");
            }

            Stage stage = new Stage();
            stage.setTitle(role.equals("utilisateur") ? "Utilisateur" : "Administrateur");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors du chargement de DepotListe.fxml");
        } catch (ClassCastException e) {
            e.printStackTrace();
            System.err.println("Erreur: Le fichier FXML n'utilise pas le bon contrôleur!");
        }
    }
}