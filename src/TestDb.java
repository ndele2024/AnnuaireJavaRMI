import dbconnection.ConnexionBd;
import dto.PersonnelDto;
import entity.Categorie;
import entity.Personnel;

import java.util.List;

public class TestDb {
    public static void main(String[] args) {
        // 1) connexion vers la même BD
        ConnexionBd conn = new ConnexionBd("personnel.db");

        // 2) insérer un enregistrement unique (email unique pour éviter le conflit si on relance)
        String unique = String.valueOf(System.currentTimeMillis());
        PersonnelDto dto = new PersonnelDto(
                "Bob", "Leroy",
                Categorie.PROFESSEUR,
                "bob."+unique+"@uqtr.ca",
                "4185551212",
                "IA"
        );
        int ins = conn.executeInsert(dto);
        System.out.println("Insertion: " + ins + " (1 = ok)");

        // 3) lister par domaine (doit trouver "IA")
        List<Personnel> byDom = conn.executeselectByDomaine("ia");
        System.out.println("SelectByDomaine('ia') → " + byDom.size() + " résultat(s)");
        if (!byDom.isEmpty()) {
            Personnel p = byDom.get(byDom.size()-1); // on prend le dernier inséré en général
            System.out.println("Matricule trouvé: " + p.getMatricule());

            // 4) ajouter en liste rouge
            int addRed = conn.executeAddToRedList(p.getMatricule());
            System.out.println("AddToRedList: " + addRed);

            // 5) vérifier liste rouge
            boolean inRed = conn.executeInRedList(p.getMatricule());
            System.out.println("InRedList? " + inRed);

            // 6) retirer de la liste rouge
            int rmRed = conn.executeRemoveToRedList(p.getMatricule());
            System.out.println("RemoveFromRedList: " + rmRed);

            // 7) re-vérifier
            boolean inRed2 = conn.executeInRedList(p.getMatricule());
            System.out.println("InRedList (après remove)? " + inRed2);
        }
    }
}
