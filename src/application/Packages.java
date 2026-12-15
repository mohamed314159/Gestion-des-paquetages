package application;

import java.util.ArrayList;
import java.util.List;

public class Packages {
	private int id;
	private String Nom;
	private String Description;
	private String lien;
	
	List<Commandes> commandes;

	public Packages(String nom, String description, String lien) {
		Nom = nom;
		Description = description;
		this.lien = lien;
		this.commandes = new ArrayList<Commandes>();
	}

	public Packages(int id, String nom, String description, String lien) {
		this.id = id;
		Nom = nom;
		Description = description;
		this.lien = lien;
		this.commandes = new ArrayList<Commandes>();
	}

	public String getNom() {
		return Nom;
	}

	public void setNom(String nom) {
		Nom = nom;
	}

	public String getDescription() {
		return Description;
	}

	public void setDescription(String description) {
		Description = description;
	}

	public String getLien() {
		return lien;
	}

	public void setLien(String lien) {
		this.lien = lien;
	}

	public List<Commandes> getCommandes() {
		return commandes;
	}

	public void setCommandes(List<Commandes> commandes) {
		this.commandes = commandes;
	}

	public int getId() {
		return id;
	}
	
}
