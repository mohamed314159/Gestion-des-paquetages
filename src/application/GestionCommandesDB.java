package application;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class GestionCommandesDB {

    // Méthode pour ajouter une commande
    public static void addCommande(Commandes commande, int packageId) {
        String sql = "INSERT INTO commandes (nom, script, packageId) VALUES (?, ?, ?)";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, commande.getNom());
            stmt.setString(2, commande.getScript());
            stmt.setInt(3, packageId);
            
            stmt.executeUpdate();
            System.out.println("Commande ajoutée avec succès: " + commande.getNom());
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Méthode pour récupérer toutes les commandes
    public static List<Commandes> getAllCommandes() {
        List<Commandes> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commandes";
        
        try (Statement stmt = DBConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                String script = rs.getString("script");
                int packageId = rs.getInt("packageId");
                
                Commandes commande = new Commandes(id, nom, script);
                commandes.add(commande);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        return commandes;
    }

    // Méthode pour récupérer les commandes par package
    public static List<Commandes> getCommandesByPackageId(int packageId) {
        List<Commandes> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commandes WHERE packageId = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, packageId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String nom = rs.getString("nom");
                String script = rs.getString("script");
                
                Commandes commande = new Commandes(id, nom, script);
                commandes.add(commande);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        return commandes;
    }

    // Méthode pour récupérer une commande par son ID
    public static Commandes getCommandeById(int id) {
        String sql = "SELECT * FROM commandes WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String nom = rs.getString("nom");
                String script = rs.getString("script");
                int packageId = rs.getInt("packageId");
                
                return new Commandes(id, nom, script);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        return null;
    }

    // Méthode pour modifier une commande
    public static void updateCommande(int id, String nom, String script, int packageId) {
        String sql = "UPDATE commandes SET nom = ?, script = ?, packageId = ? WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, nom);
            stmt.setString(2, script);
            stmt.setInt(3, packageId);
            stmt.setInt(4, id);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Commande modifiée avec succès (ID: " + id + ")");
            } else {
                System.out.println("Aucune commande trouvée avec l'ID: " + id);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Méthode pour supprimer une commande
    public static void deleteCommande(int id) {
        String sql = "DELETE FROM commandes WHERE id = ?";
        
        try (PreparedStatement stmt = DBConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Commande supprimée avec succès (ID: " + id + ")");
            } else {
                System.out.println("Aucune commande trouvée avec l'ID: " + id);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}