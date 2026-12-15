package application;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GestionPackagesDB {

    // Méthode pour ajouter un package
    public static void addPackage(Packages pkg, int depotId) {
        String sql = "INSERT INTO packages (nom, description, lien, depotId) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, pkg.getNom());
            stmt.setString(2, pkg.getDescription());
            stmt.setString(3, pkg.getLien());
            if (depotId != 0)
            {
            	stmt.setInt(4, depotId);
            }
            else
            {
            	stmt.setString(4, null);
            }
            stmt.executeUpdate();
            System.out.println("Package ajouté avec succès: " + pkg.getNom());
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Méthode pour récupérer tous les packages
    public static List<Packages> getAllPackages() {
        List<Packages> packages = new ArrayList<>();
        String sql = "SELECT * FROM packages";
        
        try (Statement stmt = DBConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                String description = rs.getString("description");
                String lien = rs.getString("lien");
                
                Packages pkg = new Packages(id, nom, description, lien);
                
                // Charger les commandes associées
                pkg.setCommandes(GestionCommandesDB.getCommandesByPackageId(id));
                
                packages.add(pkg);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        return packages;
    }

    // Méthode pour récupérer les packages par dépôt
    public static List<Packages> getPackagesByDepotId(int depotId) {
        List<Packages> packages = new ArrayList<>();
        String sql = "SELECT * FROM packages WHERE depotId = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, depotId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                String description = rs.getString("description");
                String lien = rs.getString("lien");
                
                Packages pkg = new Packages(id, nom, description, lien);
                pkg.setCommandes(GestionCommandesDB.getCommandesByPackageId(id));
                
                packages.add(pkg);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        return packages;
    }

    // Méthode pour récupérer un package par son ID
    public static Packages getPackageById(int id) {
        String sql = "SELECT * FROM packages WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String nom = rs.getString("nom");
                String description = rs.getString("description");
                String lien = rs.getString("lien");
                
                Packages pkg = new Packages(id, nom, description, lien);
                pkg.setCommandes(GestionCommandesDB.getCommandesByPackageId(id));
                
                return pkg;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        return null;
    }

    // Méthode pour modifier un package
    public static void updatePackage(int id, String nom, String description, String lien) {
        String sql = "UPDATE packages SET nom = ?, description = ?, lien = ? WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, nom);
            stmt.setString(2, description);
            stmt.setString(3, lien);
            stmt.setInt(4, id);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Package modifié avec succès (ID: " + id + ")");
            } else {
                System.out.println("Aucun package trouvé avec l'ID: " + id);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Méthode pour supprimer un package
    public static void deletePackage(int id) {
        String sql = "DELETE FROM packages WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Package supprimé avec succès (ID: " + id + ")");
            } else {
                System.out.println("Aucun package trouvé avec l'ID: " + id);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void assignPackageToDepot(int packageId, int depotId) {
        String sql = "UPDATE packages SET depotId = ? WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, depotId);
            stmt.setInt(2, packageId);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Package assigné au dépôt avec succès (ID: " + packageId + ")");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void removePackageFromDepot(int packageId) {
        String sql = "UPDATE packages SET depotId = NULL WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, packageId);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Package retiré du dépôt avec succès (ID: " + packageId + ")");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static List<Packages> getPackagesWithoutDepot() {
        List<Packages> packages = new ArrayList<>();
        String sql = "SELECT * FROM packages WHERE depotId IS NULL";
        
        try (Statement stmt = DBConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                String description = rs.getString("description");
                String lien = rs.getString("lien");
                
                Packages pkg = new Packages(id, nom, description, lien);
                packages.add(pkg);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        return packages;
    }
   	
	
}