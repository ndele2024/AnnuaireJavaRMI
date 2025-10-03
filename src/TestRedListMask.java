import dbconnection.ConnexionBd;
import dto.PersonnelDto;
import entity.Categorie;
import entity.Personnel;
import repository.GestionnairePersonnel;
import repository.PersonnelRepostory;

import java.util.List;

public class TestRedListMask {
    public static void main(String[] args) {
        ConnexionBd conn = new ConnexionBd("personnel.db");
        PersonnelRepostory repo = new PersonnelRepostory(conn);
        GestionnairePersonnel g = new GestionnairePersonnel(repo);

        // 1) Ajout d'un prof en "Math" (email unique pour éviter conflits)
        String uniq = String.valueOf(System.currentTimeMillis());
        PersonnelDto dto = new PersonnelDto("Masky", "Prof", Categorie.PROFESSEUR,
                "masky."+uniq+"@uqtr.ca", "5551111", "Math");
        g.add(dto);

        // 2) Lire les profs par domaine "math" → devrait contenir notre personne complète
        List<Personnel> before = g.selectByDomaine("math");
        Personnel p = before.get(before.size() - 1);
        System.out.println("AVANT rouge → " + p);

        // 3) Le passer en liste rouge
        String matricule = p.getMatricule();
        g.addToRedList(matricule);

        // 4) Relecture (masquée)
        List<Personnel> after = g.selectByDomaine("math");
        Personnel masked = after.get(after.size() - 1);
        System.out.println("APRES rouge → nom=" + masked.getNom() +
                ", prenom=" + masked.getPrenom() +
                ", email=" + masked.getEmail() +      // devrait être null
                ", isRouge=" + masked.isRouge());     // devrait être true
    }
}
