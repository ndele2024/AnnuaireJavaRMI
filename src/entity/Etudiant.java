package entity;

public class Etudiant extends Membre {
    private String programme;
    public Etudiant(String id, String prenom, String nom, Categorie categorie, String email, String matricule, String phone,String domaine, String programme) {
        super(id, prenom, nom, categorie, email, matricule, phone, domaine);
        this.programme = programme;
    }

    public String getProgramme() {
        return programme;
    }

    public void setProgramme(String programme) {
        this.programme = programme;
    }
}
