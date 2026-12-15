package application;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GestionDepotDB {

    // Méthode pour ajouter un dépôt
    public static void addDepot(Depot depot) {
        String sql = "INSERT INTO depot (nom, description, lien) VALUES (?, ?, ?)";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, depot.getNom());
            stmt.setString(2, depot.getDescription());
            stmt.setString(3, depot.getLien());
            
            stmt.executeUpdate();
            System.out.println("Dépôt ajouté avec succès: " + depot.getNom());
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Méthode pour récupérer tous les dépôts
    public static List<Depot> getAllDepots() {
        List<Depot> depots = new ArrayList<>();
        String sql = "SELECT * FROM depot";
        
        try (Statement stmt = DBConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                String description = rs.getString("description");
                String lien = rs.getString("lien");
                
                Depot depot = new Depot(id, nom, description, lien);
                
                // Charger les packages associés
                depot.setPackages(GestionPackagesDB.getPackagesByDepotId(id));
                
                depots.add(depot);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        return depots;
    }

    // Méthode pour récupérer un dépôt par son ID
    public static Depot getDepotById(int id) {
        String sql = "SELECT * FROM depot WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String nom = rs.getString("nom");
                String description = rs.getString("description");
                String lien = rs.getString("lien");
                
                Depot depot = new Depot(id, nom, description, lien);
                depot.setPackages(GestionPackagesDB.getPackagesByDepotId(id));
                
                return depot;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        return null;
    }

    // Méthode pour modifier un dépôt
    public static void updateDepot(int id, String nom, String description, String lien) {
        String sql = "UPDATE depot SET nom = ?, description = ?, lien = ? WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, nom);
            stmt.setString(2, description);
            stmt.setString(3, lien);
            stmt.setInt(4, id);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Dépôt modifié avec succès (ID: " + id + ")");
            } else {
                System.out.println("Aucun dépôt trouvé avec l'ID: " + id);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Méthode pour supprimer un dépôt
    public static void deleteDepot(int id) {
        String sql = "DELETE FROM depot WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Dépôt supprimé avec succès (ID: " + id + ")");
            } else {
                System.out.println("Aucun dépôt trouvé avec l'ID: " + id);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}