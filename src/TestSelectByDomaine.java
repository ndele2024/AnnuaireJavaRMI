import dbconnection.ConnexionBd;
import dto.MembreDto;
import entity.Categorie;
import entity.Membre;
import repository.GestionnaireMembre;
import repository.MembreRepostory;

import java.util.List;

public class TestSelectByDomaine {
    public static void main(String[] args) {
        // 1) Brancher la BD -> Repository -> Gestionnaire
        ConnexionBd conn = new ConnexionBd("annuaire.db");
        MembreRepostory repo = new MembreRepostory(conn);
        GestionnaireMembre gestionnaire = new GestionnaireMembre(repo);

        // 2) Ajouter UNE personne avec un email unique (pour éviter le conflit si tu relances)
        String unique = String.valueOf(System.currentTimeMillis());
        MembreDto dto = new MembreDto(
                "TestPrenom", "TestNom",
                Categorie.PROFESSEUR,
                "test."+unique+"@uqtr.ca",
                "5550000",
                "Math"
        );
        boolean added = gestionnaire.add(dto);
        System.out.println("Ajout ok ? " + added);

        // 3) Chercher par domaine (insensible à la casse)
        List<Membre> results = gestionnaire.selectByDomaine("math");
        System.out.println("Résultats pour domaine 'math' : " + results.size());

        // 4) Afficher le dernier (souvent celui qu'on vient d'insérer)
        if (!results.isEmpty()) {
            Membre p = results.get(results.size() - 1);
            System.out.println("Dernier trouvé : " + p);
        } else {
            System.out.println("Aucun résultat.");
        }
    }
}
