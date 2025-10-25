package entity;

public class Professeur extends Membre {
    private String officePhone;
    private String domaine;

    public Professeur(String id, String prenom, String nom, Categorie categorie, String email, String matricule, String phone, String domaine) {
        super(id, prenom, nom, categorie, email, matricule, phone, domaine);

    }

    public String getOfficePhone() {
        return officePhone;
    }

    public void setOfficePhone(String officePhone) {
        this.officePhone = officePhone;
    }

    public String getDomaine() {
        return domaine;
    }

    public void setDomaine(String domaine) {
        this.domaine = domaine;
    }
}
