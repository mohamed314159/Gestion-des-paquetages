package application;

import java.util.ArrayList;
import java.util.List;

public class Depot {
	private int id;
	private String nom;
	private String Description;
	private String Lien;
	
	private List<Packages> packages;

	public Depot(String nom, String description, String lien) {
		this.nom = nom;
		Description = description;
		Lien = lien;
		packages = new ArrayList<Packages>();
	}

	public Depot(int id, String nom, String description, String lien) {
		this.id = id;
		this.nom = nom;
		Description = description;
		Lien = lien;
		packages = new ArrayList<Packages>();
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getDescription() {
		return Description;
	}

	public void setDescription(String description) {
		Description = description;
	}

	public String getLien() {
		return Lien;
	}

	public void setLien(String lien) {
		Lien = lien;
	}

	public List<Packages> getPackages() {
		return packages;
	}

	public void setPackages(List<Packages> packages) {
		this.packages = packages;
	}

	public int getId() {
		return id;
	}
	
}
