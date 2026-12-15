package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
	private static Connection con;
	
	public static Connection getConnection() {
		if (con == null) {
			try {
				String url = "jdbc:mysql://localhost:3306/projet";
				con = DriverManager.getConnection(url, "root", "");
				System.out.println("Connexion bien rétabli !!");
			} catch (SQLException ex) {
				System.out.println("Erreur : " + ex.getMessage());
			}
		}
		return con;
	}
	 public static void main(String[]args){
		 Connection c = DBConnection.getConnection();
	}
}