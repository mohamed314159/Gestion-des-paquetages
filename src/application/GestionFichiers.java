package application;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;

public class GestionFichiers {

    private static final String DOSSIER_SAUVEGARDES = "sauvegardes/";
    private static final String DOSSIER_EXPORTS = "exports/";
    private static final String DOSSIER_LOGS = "logs/";

    // Initialiser les dossiers nécessaires
    static {
        try {
            Files.createDirectories(Paths.get(DOSSIER_SAUVEGARDES));
            Files.createDirectories(Paths.get(DOSSIER_EXPORTS));
            Files.createDirectories(Paths.get(DOSSIER_LOGS));
        } catch (IOException e) {
            System.err.println("Erreur lors de la création des dossiers : " + e.getMessage());
        }
    }

    // ========== SAUVEGARDE DES PACKAGES ==========
    
    public static void sauvegarderPackages(List<Packages> packages, String nomFichier) {
        String chemin = DOSSIER_SAUVEGARDES + nomFichier + ".txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(chemin))) {
            for (Packages pkg : packages) {
                writer.write("PACKAGE_ID:" + pkg.getId());
                writer.newLine();
                writer.write("NOM:" + pkg.getNom());
                writer.newLine();
                writer.write("DESCRIPTION:" + (pkg.getDescription() != null ? pkg.getDescription() : ""));
                writer.newLine();
                writer.write("LIEN:" + (pkg.getLien() != null ? pkg.getLien() : ""));
                writer.newLine();
                
                if (pkg.getCommandes() != null && !pkg.getCommandes().isEmpty()) {
                    writer.write("COMMANDES:" + pkg.getCommandes().size());
                    writer.newLine();
                    for (Commandes cmd : pkg.getCommandes()) {
                        writer.write("  CMD_ID:" + cmd.getId());
                        writer.newLine();
                        writer.write("  CMD_NOM:" + cmd.getNom());
                        writer.newLine();
                        writer.write("  CMD_SCRIPT:" + cmd.getScript().replace("\n", "\\n"));
                        writer.newLine();
                    }
                }
                writer.write("---END_PACKAGE---");
                writer.newLine();
            }
            System.out.println("Packages sauvegardés dans : " + chemin);
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== LECTURE DES PACKAGES ==========
    
    public static List<Packages> chargerPackages(String nomFichier) {
        List<Packages> packages = new ArrayList<>();
        String chemin = DOSSIER_SAUVEGARDES + nomFichier + ".txt";
        
        try (BufferedReader reader = new BufferedReader(new FileReader(chemin))) {
            String ligne;
            Packages packageCourant = null;
            List<Commandes> commandesCourantes = new ArrayList<>();
            
            while ((ligne = reader.readLine()) != null) {
                if (ligne.startsWith("PACKAGE_ID:")) {
                    if (packageCourant != null) {
                        packageCourant.setCommandes(new ArrayList<>(commandesCourantes));
                        packages.add(packageCourant);
                        commandesCourantes.clear();
                    }
                    int id = Integer.parseInt(ligne.substring(11));
                    packageCourant = new Packages(id, "", "", "");
                } else if (ligne.startsWith("NOM:") && packageCourant != null) {
                    packageCourant.setNom(ligne.substring(4));
                } else if (ligne.startsWith("DESCRIPTION:") && packageCourant != null) {
                    packageCourant.setDescription(ligne.substring(12));
                } else if (ligne.startsWith("LIEN:") && packageCourant != null) {
                    packageCourant.setLien(ligne.substring(5));
                } else if (ligne.startsWith("  CMD_ID:")) {
                    int cmdId = Integer.parseInt(ligne.substring(9).trim());
                    String cmdNom = reader.readLine().substring(10).trim();
                    String cmdScript = reader.readLine().substring(12).trim().replace("\\n", "\n");
                    commandesCourantes.add(new Commandes(cmdId, cmdNom, cmdScript));
                } else if (ligne.startsWith("---END_PACKAGE---") && packageCourant != null) {
                    packageCourant.setCommandes(new ArrayList<>(commandesCourantes));
                    packages.add(packageCourant);
                    packageCourant = null;
                    commandesCourantes.clear();
                }
            }
            
            System.out.println("Packages chargés depuis : " + chemin);
        } catch (IOException | NumberFormatException e) {
            System.err.println("Erreur lors du chargement : " + e.getMessage());
            e.printStackTrace();
        }
        
        return packages;
    }

    // ========== EXPORT CSV ==========
    
    public static void exporterPackagesCSV(List<Packages> packages, String nomFichier) {
        String chemin = DOSSIER_EXPORTS + nomFichier + ".csv";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(chemin))) {
            // En-tête
            writer.write("ID,Nom,Description,Lien,Nombre_Commandes");
            writer.newLine();
            
            // Données
            for (Packages pkg : packages) {
                writer.write(pkg.getId() + ",");
                writer.write("\"" + pkg.getNom() + "\",");
                writer.write("\"" + (pkg.getDescription() != null ? pkg.getDescription() : "") + "\",");
                writer.write("\"" + (pkg.getLien() != null ? pkg.getLien() : "") + "\",");
                writer.write((pkg.getCommandes() != null ? pkg.getCommandes().size() : 0) + "");
                writer.newLine();
            }
            
            System.out.println("Export CSV réussi : " + chemin);
        } catch (IOException e) {
            System.err.println("Erreur lors de l'export CSV : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== EXPORT COMMANDES CSV ==========
    
    public static void exporterCommandesCSV(List<Commandes> commandes, String nomFichier) {
        String chemin = DOSSIER_EXPORTS + nomFichier + ".csv";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(chemin))) {
            writer.write("ID,Nom,Script");
            writer.newLine();
            
            for (Commandes cmd : commandes) {
                writer.write(cmd.getId() + ",");
                writer.write("\"" + cmd.getNom() + "\",");
                writer.write("\"" + cmd.getScript().replace("\"", "\"\"") + "\"");
                writer.newLine();
            }
            
            System.out.println("Export CSV commandes réussi : " + chemin);
        } catch (IOException e) {
            System.err.println("Erreur lors de l'export CSV : " + e.getMessage());
        }
    }

    // ========== LOGS ==========
    
    public static void ecrireLog(String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String nomFichierLog = "application_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".log";
        String chemin = DOSSIER_LOGS + nomFichierLog;
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(chemin, true))) {
            writer.write("[" + timestamp + "] " + message);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Erreur lors de l'écriture du log : " + e.getMessage());
        }
    }

    // ========== SAUVEGARDE AUTOMATIQUE ==========
    
    public static void sauvegardeAutomatique() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String nomFichier = "auto_save_" + timestamp;
        
        List<Packages> packages = GestionPackagesDB.getAllPackages();
        sauvegarderPackages(packages, nomFichier);
        ecrireLog("Sauvegarde automatique effectuée : " + nomFichier);
    }

    // ========== RAPPORT STATISTIQUES ==========
    
    public static void genererRapportStatistiques(List<Packages> packages, String nomFichier) {
        String chemin = DOSSIER_EXPORTS + nomFichier + "_rapport.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(chemin))) {
            writer.write("=== RAPPORT STATISTIQUES ===");
            writer.newLine();
            writer.write("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.newLine();
            writer.newLine();
            
            writer.write("Nombre total de packages: " + packages.size());
            writer.newLine();
            
            long totalCommandes = UtilitaireStream.compterTotalCommandes(packages);
            writer.write("Nombre total de commandes: " + totalCommandes);
            writer.newLine();
            writer.newLine();
            
            DoubleSummaryStatistics stats = UtilitaireStream.statistiquesCommandes(packages);
            writer.write("Statistiques des commandes par package:");
            writer.newLine();
            writer.write("  - Moyenne: " + String.format("%.2f", stats.getAverage()));
            writer.newLine();
            writer.write("  - Minimum: " + (int)stats.getMin());
            writer.newLine();
            writer.write("  - Maximum: " + (int)stats.getMax());
            writer.newLine();
            writer.newLine();
            
            Packages pkgMax = UtilitaireStream.packageAvecPlusDeCommandes(packages);
            if (pkgMax != null) {
                writer.write("Package avec le plus de commandes: " + pkgMax.getNom());
                writer.write(" (" + pkgMax.getCommandes().size() + " commandes)");
                writer.newLine();
            }
            
            System.out.println("Rapport généré : " + chemin);
        } catch (IOException e) {
            System.err.println("Erreur lors de la génération du rapport : " + e.getMessage());
        }
    }
}