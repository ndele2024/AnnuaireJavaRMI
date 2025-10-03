import dbconnection.ConnexionBd;
import dto.PersonnelDto;
import entity.Categorie;
import entity.Personnel;
import repository.GestionnairePersonnel;
import repository.PersonnelRepostory;

import java.util.List;

public class TestSelectByDomaine {
    public static void main(String[] args) {
        // 1) Brancher la BD -> Repository -> Gestionnaire
        ConnexionBd conn = new ConnexionBd("personnel.db");
        PersonnelRepostory repo = new PersonnelRepostory(conn);
        GestionnairePersonnel gestionnaire = new GestionnairePersonnel(repo);

        // 2) Ajouter UNE personne avec un email unique (pour éviter le conflit si tu relances)
        String unique = String.valueOf(System.currentTimeMillis());
        PersonnelDto dto = new PersonnelDto(
                "TestPrenom", "TestNom",
                Categorie.PROFESSEUR,
                "test."+unique+"@uqtr.ca",
                "5550000",
                "Math"
        );
        boolean added = gestionnaire.add(dto);
        System.out.println("Ajout ok ? " + added);

        // 3) Chercher par domaine (insensible à la casse)
        List<Personnel> results = gestionnaire.selectByDomaine("math");
        System.out.println("Résultats pour domaine 'math' : " + results.size());

        // 4) Afficher le dernier (souvent celui qu'on vient d'insérer)
        if (!results.isEmpty()) {
            Personnel p = results.get(results.size() - 1);
            System.out.println("Dernier trouvé : " + p);
        } else {
            System.out.println("Aucun résultat.");
        }
    }
}
