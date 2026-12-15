package application;

public class Commandes {
	private int id;
	private String nom;
	private String script;
	public Commandes(int id, String nom, String script) {
		this.id = id;
		this.nom = nom;
		this.script = script;
	}
	public Commandes(String nom, String script) {
		this.nom = nom;
		this.script = script;
	}
	public String getNom() {
		return nom;
	}
	public void setNom(String nom) {
		this.nom = nom;
	}
	public String getScript() {
		return script;
	}
	public void setScript(String script) {
		this.script = script;
	}
	public int getId() {
		return id;
	}

}
