package entity;

public class Auxilliaire extends Personnel {
    private String officePhone;
    public Auxilliaire(String matricule, String prenom, String nom, Categorie categorie, String email, String phone, String domaine) {
        super(matricule, prenom, nom, categorie, email, phone, domaine);
    }
}
