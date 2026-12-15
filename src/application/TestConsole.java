package application;

import java.util.List;

public class TestConsole {
    public static void main(String[] args) {
        
        // 1. Ouverture de la connexion à la base de données
        DBConnection.getConnection();
        
        System.out.println("========== TEST GESTION DEPOT ==========");
        
        // 2. Créer et ajouter un nouveau dépôt
        Depot depot1 = new Depot(0, "Depot Ubuntu", "Dépôt officiel Ubuntu", "http://archive.ubuntu.com");
        GestionDepotDB.addDepot(depot1);
        
        Depot depot2 = new Depot(0, "Depot Debian", "Dépôt officiel Debian", "http://deb.debian.org");
        GestionDepotDB.addDepot(depot2);
        
        // 3. Récupération de tous les dépôts
        System.out.println("\n--- Liste de tous les dépôts ---");
        List<Depot> depots = GestionDepotDB.getAllDepots();
        for (Depot d : depots) {
            System.out.println(
                "ID: " + d.getId() +
                " | Nom: " + d.getNom() +
                " | Description: " + d.getDescription() +
                " | Lien: " + d.getLien()
            );
        }
        
        // 4. Récupération d'un dépôt par ID
        System.out.println("\n--- Récupération du dépôt ID=1 ---");
        Depot depotRecup = GestionDepotDB.getDepotById(1);
        if (depotRecup != null) {
            System.out.println("Dépôt trouvé: " + depotRecup.getNom());
        }
        
        // 5. Modification d'un dépôt
        System.out.println("\n--- Modification du dépôt ID=1 ---");
        GestionDepotDB.updateDepot(1, "Depot Ubuntu 24.04", "Dépôt Ubuntu version 24.04", "http://archive.ubuntu.com/ubuntu");
        
        // 6. Vérification de la modification
        Depot depotModifie = GestionDepotDB.getDepotById(1);
        if (depotModifie != null) {
            System.out.println("Après modification: " + depotModifie.getNom());
        }
        
        System.out.println("\n========== TEST GESTION PACKAGES ==========");
        
        // 7. Ajouter des packages au dépôt ID=1
        Packages pkg1 = new Packages(0, "Apache2", "Serveur web Apache", "http://apache.org");
        GestionPackagesDB.addPackage(pkg1, 1);
        
        Packages pkg2 = new Packages(0, "MySQL", "Système de gestion de base de données", "http://mysql.com");
        GestionPackagesDB.addPackage(pkg2, 1);
        
        Packages pkg3 = new Packages(0, "PHP", "Langage de programmation PHP", "http://php.net");
        GestionPackagesDB.addPackage(pkg3, 2);
        
        // 8. Récupération de tous les packages
        System.out.println("\n--- Liste de tous les packages ---");
        List<Packages> packages = GestionPackagesDB.getAllPackages();
        for (Packages p : packages) {
            System.out.println(
                "ID: " + p.getId() +
                " | Nom: " + p.getNom() +
                " | Description: " + p.getDescription() +
                " | Lien: " + p.getLien()
            );
        }
        
        // 9. Récupération des packages d'un dépôt spécifique
        System.out.println("\n--- Packages du dépôt ID=1 ---");
        List<Packages> packagesDepot1 = GestionPackagesDB.getPackagesByDepotId(1);
        for (Packages p : packagesDepot1) {
            System.out.println("Package: " + p.getNom());
        }
        
        // 10. Modification d'un package
        System.out.println("\n--- Modification du package ID=1 ---");
        GestionPackagesDB.updatePackage(1, "Apache2 Server", "Serveur web Apache HTTP", "http://httpd.apache.org");
        
        // 11. Vérification de la modification
        Packages pkgModifie = GestionPackagesDB.getPackageById(1);
        if (pkgModifie != null) {
            System.out.println("Après modification: " + pkgModifie.getNom());
        }
        
        System.out.println("\n========== TEST GESTION COMMANDES ==========");
        
        // 12. Ajouter des commandes au package ID=1
        Commandes cmd1 = new Commandes(0, "install", "apt-get install apache2");
        GestionCommandesDB.addCommande(cmd1,1);
        
        Commandes cmd2 = new Commandes(0, "start", "systemctl start apache2");
        GestionCommandesDB.addCommande(cmd2,1);
        
        Commandes cmd3 = new Commandes(0, "stop", "systemctl stop apache2");
        GestionCommandesDB.addCommande(cmd3,1);
        
        Commandes cmd4 = new Commandes(0, "install", "apt-get install mysql-server");
        GestionCommandesDB.addCommande(cmd4,2);
        
        // 13. Récupération de toutes les commandes
        System.out.println("\n--- Liste de toutes les commandes ---");
        List<Commandes> commandes = GestionCommandesDB.getAllCommandes();
        for (Commandes c : commandes) {
            System.out.println(
                "ID: " + c.getId() +
                " | Nom: " + c.getNom() +
                " | Script: " + c.getScript()
            );
        }
        
        // 14. Récupération des commandes d'un package spécifique
        System.out.println("\n--- Commandes du package ID=1 (Apache2) ---");
        List<Commandes> commandesPkg1 = GestionCommandesDB.getCommandesByPackageId(1);
        for (Commandes c : commandesPkg1) {
            System.out.println("Commande: " + c.getNom() + " -> " + c.getScript());
        }
        
        // 15. Modification d'une commande
        System.out.println("\n--- Modification de la commande ID=1 ---");
        GestionCommandesDB.updateCommande(1, "install-apache", "apt-get install -y apache2", 1);
        
        // 16. Vérification de la modification
        Commandes cmdModifie = GestionCommandesDB.getCommandeById(1);
        if (cmdModifie != null) {
            System.out.println("Après modification: " + cmdModifie.getNom() + " -> " + cmdModifie.getScript());
        }
        
        System.out.println("\n========== TEST SUPPRESSION ==========");
        
        // 17. Supprimer une commande
        System.out.println("\n--- Suppression de la commande ID=3 ---");
        GestionCommandesDB.deleteCommande(3);
        
        // 18. Supprimer un package
        System.out.println("\n--- Suppression du package ID=3 ---");
        GestionPackagesDB.deletePackage(3);
        
        // 19. Supprimer un dépôt
        System.out.println("\n--- Suppression du dépôt ID=2 ---");
        GestionDepotDB.deleteDepot(2);
        
        // 20. Vérification finale - Affichage de tout ce qui reste
        System.out.println("\n========== VERIFICATION FINALE ==========");
        
        System.out.println("\n--- Dépôts restants ---");
        List<Depot> depotsFinaux = GestionDepotDB.getAllDepots();
        for (Depot d : depotsFinaux) {
            System.out.println("Dépôt: " + d.getNom());
            
            // Afficher les packages de ce dépôt
            List<Packages> pkgs = GestionPackagesDB.getPackagesByDepotId(d.getId());
            for (Packages p : pkgs) {
                System.out.println("  └─ Package: " + p.getNom());
                
                // Afficher les commandes de ce package
                List<Commandes> cmds = GestionCommandesDB.getCommandesByPackageId(p.getId());
                for (Commandes c : cmds) {
                    System.out.println("      └─ Commande: " + c.getNom());
                }
            }
        }
        
        System.out.println("\n========== TESTS TERMINES ==========");
    }
}