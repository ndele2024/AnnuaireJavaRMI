package entity;

public class Etudiant extends Personnel{
    private String programme;
    public Etudiant(String matricule, String prenom, String nom, Categorie categorie, String email, String phone,String domaine, String programme) {
        super(matricule, prenom, nom, categorie, email, phone, domaine);
        this.programme = programme;
    }

    public String getProgramme() {
        return programme;
    }

    public void setProgramme(String programme) {
        this.programme = programme;
    }
}
