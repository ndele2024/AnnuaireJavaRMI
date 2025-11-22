package entity;

import java.io.Serializable;

public class Membre implements Serializable {
    private String id;
    private  String prenom;
    private String nom;
    private Categorie categorie;
    private String email;
    private String phone;
    private String matricule;
    private String domaine;
    private boolean isRouge;


    public Membre(String id, String prenom, String nom, Categorie categorie, String email, String matricule, String phone, String domaine) {
        this.id = id;
        this.prenom = prenom;
        this.nom = nom;
        this.categorie = categorie;
        this.email = email;
        this.matricule = matricule;
        this.phone = phone;
        this.domaine = domaine;
        isRouge = false;
    }

    public Membre() {

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDomaine() {
        return domaine;
    }

    public void setDomaine(String domaine) {
        this.domaine = domaine;
    }

    public boolean isRouge() {
        return isRouge;
    }

    public void setRouge(boolean rouge) {
        isRouge = rouge;
    }

    @Override
    public String toString() {
        return "Personnel{" +
                "id='" + id + '\'' +
                ", prenom='" + prenom + '\'' +
                ", nom='" + nom + '\'' +
                ", categorie=" + categorie +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", domaine='" + domaine + '\'' +
                ", isRouge=" + isRouge +
                '}';
    }
}
