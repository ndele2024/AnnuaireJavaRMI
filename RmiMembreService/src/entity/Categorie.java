package entity;

public enum Categorie {
    PROFESSEUR("Professeur"),
    AUXILLIAIRE("Auxilliaire"),
    ETUDIANT("Etudiant");

    private String valeur;

    Categorie(String valeur){
        this.valeur = valeur;
    }


    @Override
    public String toString() {
        return this.valeur;
    }
}
