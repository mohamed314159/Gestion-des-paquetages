package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Démarrer les tâches automatiques
            demarrerTachesAutomatiques();
            
            // Charger le fichier FXML principal
            Parent root = FXMLLoader.load(getClass().getResource("Depart.fxml"));
            
            // Créer la scène
            Scene scene = new Scene(root, 600, 400);
            
            // Configurer la fenêtre principale
            primaryStage.setTitle("Menu de Départ");
            primaryStage.setScene(scene);
            primaryStage.show();
            
            // Log de démarrage
            GestionFichiers.ecrireLog("Application démarrée");
            
        } catch(Exception e) {
            e.printStackTrace();
            GestionFichiers.ecrireLog("ERREUR au démarrage: " + e.getMessage());
        }
    }

    private void demarrerTachesAutomatiques() {
        // Sauvegarde automatique toutes les 30 minutes
        GestionTaches.demarrerSauvegardeAutomatique(30);
        
        // Notifications toutes les 60 minutes
        GestionTaches.demarrerNotificationsPeriodiques(60);
        
        // Surveillance de la base de données toutes les 5 minutes
        GestionTaches.demarrerSurveillanceDB(5);
        
        System.out.println("Tâches automatiques démarrées avec succès!");
    }

    @Override
    public void stop() {
        // Arrêter proprement toutes les tâches avant de fermer
        GestionTaches.arreterToutesLesTaches();
        GestionFichiers.ecrireLog("Application fermée");
        System.out.println("Application fermée proprement.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}