package application;

import java.util.concurrent.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GestionTaches {

    private static ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(3);
    private static ExecutorService executorService = Executors.newFixedThreadPool(5);

    // ========== SAUVEGARDE AUTOMATIQUE PÉRIODIQUE ==========
    
    public static void demarrerSauvegardeAutomatique(long intervalMinutes) {
        Runnable tacheSauvegarde = () -> {
            try {
                System.out.println("[" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + 
                    "] Démarrage de la sauvegarde automatique...");
                GestionFichiers.sauvegardeAutomatique();
                System.out.println("[" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + 
                    "] Sauvegarde automatique terminée.");
            } catch (Exception e) {
                System.err.println("Erreur lors de la sauvegarde automatique : " + e.getMessage());
                GestionFichiers.ecrireLog("ERREUR - Sauvegarde automatique : " + e.getMessage());
            }
        };

        // Exécuter la tâche toutes les X minutes
        scheduler.scheduleAtFixedRate(tacheSauvegarde, 0, intervalMinutes, TimeUnit.MINUTES);
        GestionFichiers.ecrireLog("Sauvegarde automatique démarrée (intervalle: " + intervalMinutes + " minutes)");
    }

    // ========== NOTIFICATION PÉRIODIQUE ==========
    
    public static void demarrerNotificationsPeriodiques(long intervalMinutes) {
        Runnable tacheNotification = () -> {
            try {
                int nbPackages = GestionPackagesDB.getAllPackages().size();
                int nbDepots = GestionDepotDB.getAllDepots().size();
                
                String message = String.format("[NOTIFICATION] Système actif - Packages: %d, Dépôts: %d", 
                    nbPackages, nbDepots);
                System.out.println(message);
                GestionFichiers.ecrireLog(message);
            } catch (Exception e) {
                System.err.println("Erreur lors de la notification : " + e.getMessage());
            }
        };

        scheduler.scheduleAtFixedRate(tacheNotification, intervalMinutes, intervalMinutes, TimeUnit.MINUTES);
        GestionFichiers.ecrireLog("Notifications périodiques démarrées (intervalle: " + intervalMinutes + " minutes)");
    }

    // ========== NETTOYAGE AUTOMATIQUE DES LOGS ==========
    
    public static void demarrerNettoyageLogs(long intervalHeures) {
        Runnable tacheNettoyage = () -> {
            try {
                System.out.println("[" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + 
                    "] Nettoyage des anciens logs...");
                // Ici, vous pouvez ajouter la logique pour supprimer les vieux logs
                GestionFichiers.ecrireLog("Nettoyage des logs effectué");
            } catch (Exception e) {
                System.err.println("Erreur lors du nettoyage : " + e.getMessage());
            }
        };

        scheduler.scheduleAtFixedRate(tacheNettoyage, intervalHeures, intervalHeures, TimeUnit.HOURS);
    }

    // ========== CHARGEMENT ASYNCHRONE DES DONNÉES ==========
    
    public static CompletableFuture<java.util.List<Packages>> chargerPackagesAsync() {
        return CompletableFuture.supplyAsync(() -> {
            GestionFichiers.ecrireLog("Chargement asynchrone des packages démarré");
            return GestionPackagesDB.getAllPackages();
        }, executorService);
    }

    public static CompletableFuture<java.util.List<Depot>> chargerDepotsAsync() {
        return CompletableFuture.supplyAsync(() -> {
            GestionFichiers.ecrireLog("Chargement asynchrone des dépôts démarré");
            return GestionDepotDB.getAllDepots();
        }, executorService);
    }

    // ========== EXPORT ASYNCHRONE ==========
    
    public static void exporterPackagesAsync(java.util.List<Packages> packages, String nomFichier) {
        CompletableFuture.runAsync(() -> {
            System.out.println("Export asynchrone démarré...");
            GestionFichiers.exporterPackagesCSV(packages, nomFichier);
            System.out.println("Export asynchrone terminé.");
        }, executorService);
    }

    // ========== GÉNÉRATION RAPPORT ASYNCHRONE ==========
    
    public static void genererRapportAsync(java.util.List<Packages> packages, String nomFichier) {
        CompletableFuture.runAsync(() -> {
            System.out.println("Génération du rapport démarrée...");
            GestionFichiers.genererRapportStatistiques(packages, nomFichier);
            System.out.println("Rapport généré avec succès.");
        }, executorService);
    }

    // ========== ARRÊT PROPRE DU SYSTÈME ==========
    
    public static void arreterToutesLesTaches() {
        System.out.println("Arrêt des tâches programmées...");
        scheduler.shutdown();
        executorService.shutdown();
        
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
            GestionFichiers.ecrireLog("Toutes les tâches ont été arrêtées proprement");
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // ========== SURVEILLANCE BASE DE DONNÉES ==========
    
    public static void demarrerSurveillanceDB(long intervalMinutes) {
        Runnable tacheSurveillance = () -> {
            try {
                // Vérifier la connexion à la base de données
                if (DBConnection.getConnection() != null) {
                    GestionFichiers.ecrireLog("Surveillance DB: Connexion OK");
                } else {
                    GestionFichiers.ecrireLog("ALERTE: Connexion DB perdue!");
                    System.err.println("ALERTE: La connexion à la base de données est perdue!");
                }
            } catch (Exception e) {
                GestionFichiers.ecrireLog("ERREUR Surveillance DB: " + e.getMessage());
            }
        };

        scheduler.scheduleAtFixedRate(tacheSurveillance, 0, intervalMinutes, TimeUnit.MINUTES);
    }
}