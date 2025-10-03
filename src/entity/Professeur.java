package entity;

public class Professeur extends Personnel {
    private String officePhone;
    private String domaine;

    public Professeur(String matricule, String prenom, String nom, Categorie categorie, String email, String phone, String domaine) {
        super(matricule, prenom, nom, categorie, email, phone, domaine);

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
