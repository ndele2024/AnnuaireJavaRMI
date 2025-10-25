package entity;

public class Auxilliaire extends Membre {
    private String officePhone;
    public Auxilliaire(String id, String prenom, String nom, Categorie categorie, String email, String matricule, String phone, String domaine) {
        super(id, prenom, nom, categorie, email, matricule, phone, domaine);
    }
}
