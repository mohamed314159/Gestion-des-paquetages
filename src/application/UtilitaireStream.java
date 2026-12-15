package application;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;

public class UtilitaireStream {

    // Filtrer les packages par nom (contient une chaîne)
    public static List<Packages> filtrerPackagesParNom(List<Packages> packages, String recherche) {
        return packages.stream()
                .filter(pkg -> pkg.getNom().toLowerCase().contains(recherche.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Filtrer les packages sans dépôt
    public static List<Packages> filtrerPackagesSansDepot(List<Packages> packages) {
        return packages.stream()
                .filter(pkg -> pkg.getCommandes() == null || pkg.getCommandes().isEmpty())
                .collect(Collectors.toList());
    }

    // Trier les packages par nom (ordre alphabétique)
    public static List<Packages> trierPackagesParNom(List<Packages> packages) {
        return packages.stream()
                .sorted(Comparator.comparing(Packages::getNom))
                .collect(Collectors.toList());
    }

    // Trier les packages par nombre de commandes (décroissant)
    public static List<Packages> trierPackagesParNombreCommandes(List<Packages> packages) {
        return packages.stream()
                .sorted(Comparator.comparingInt((Packages pkg) -> 
                    pkg.getCommandes() != null ? pkg.getCommandes().size() : 0).reversed())
                .collect(Collectors.toList());
    }

    // Trier les dépôts par nom
    public static List<Depot> trierDepotsParNom(List<Depot> depots) {
        return depots.stream()
                .sorted(Comparator.comparing(Depot::getNom))
                .collect(Collectors.toList());
    }

    // Compter le nombre total de commandes dans tous les packages
    public static long compterTotalCommandes(List<Packages> packages) {
        return packages.stream()
                .filter(pkg -> pkg.getCommandes() != null)
                .mapToLong(pkg -> pkg.getCommandes().size())
                .sum();
    }

    // Statistiques sur le nombre de commandes par package
    public static DoubleSummaryStatistics statistiquesCommandes(List<Packages> packages) {
        return packages.stream()
                .filter(pkg -> pkg.getCommandes() != null)
                .mapToDouble(pkg -> pkg.getCommandes().size())
                .summaryStatistics();
    }

    // Grouper les packages par dépôt
    public static Map<Integer, List<Packages>> grouperPackagesParDepot(List<Packages> packages) {
        return packages.stream()
                .filter(pkg -> pkg.getId() > 0)
                .collect(Collectors.groupingBy(Packages::getId));
    }

    // Obtenir les noms de tous les packages (liste unique)
    public static List<String> obtenirNomsPackages(List<Packages> packages) {
        return packages.stream()
                .map(Packages::getNom)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // Filtrer les commandes par nom
    public static List<Commandes> filtrerCommandesParNom(List<Commandes> commandes, String recherche) {
        return commandes.stream()
                .filter(cmd -> cmd.getNom().toLowerCase().contains(recherche.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Trier les commandes par nom
    public static List<Commandes> trierCommandesParNom(List<Commandes> commandes) {
        return commandes.stream()
                .sorted(Comparator.comparing(Commandes::getNom))
                .collect(Collectors.toList());
    }

    // Compter les packages par dépôt
    public static Map<Integer, Long> compterPackagesParDepot(List<Packages> packages) {
        return packages.stream()
                .filter(pkg -> pkg.getId() > 0)
                .collect(Collectors.groupingBy(Packages::getId, Collectors.counting()));
    }

    // Obtenir le package avec le plus de commandes
    public static Packages packageAvecPlusDeCommandes(List<Packages> packages) {
        return packages.stream()
                .filter(pkg -> pkg.getCommandes() != null && !pkg.getCommandes().isEmpty())
                .max(Comparator.comparingInt(pkg -> pkg.getCommandes().size()))
                .orElse(null);
    }

    // Vérifier si un package existe par nom
    public static boolean packageExiste(List<Packages> packages, String nom) {
        return packages.stream()
                .anyMatch(pkg -> pkg.getNom().equalsIgnoreCase(nom));
    }

    // Obtenir les packages qui ont au moins N commandes
    public static List<Packages> packagesAvecMinimumCommandes(List<Packages> packages, int minimum) {
        return packages.stream()
                .filter(pkg -> pkg.getCommandes() != null && pkg.getCommandes().size() >= minimum)
                .collect(Collectors.toList());
    }
}