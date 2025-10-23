import dbconnection.ConnexionBd;
import dto.MembreDto;
import entity.Categorie;
import entity.Membre;
import repository.GestionnaireMembre;
import repository.MembreRepostory;

import java.util.List;

public class TestRedListMask {
    public static void main(String[] args) {
        ConnexionBd conn = new ConnexionBd("annuaire.db");
        MembreRepostory repo = new MembreRepostory(conn);
        GestionnaireMembre g = new GestionnaireMembre(repo);

        // 1) Ajout d'un prof en "Math" (email unique pour éviter conflits)
        String uniq = String.valueOf(System.currentTimeMillis());
        MembreDto dto = new MembreDto("Masky", "Prof", Categorie.PROFESSEUR,
                "masky."+uniq+"@uqtr.ca", "5551111", "Math");
        g.add(dto);

        // 2) Lire les profs par domaine "math" → devrait contenir notre personne complète
        List<Membre> before = g.selectByDomaine("math");
        Membre p = before.get(before.size() - 1);
        System.out.println("AVANT rouge → " + p);

        // 3) Le passer en liste rouge
        String matricule = p.getId();
        g.addToRedList(matricule);

        // 4) Relecture (masquée)
        List<Membre> after = g.selectByDomaine("math");
        Membre masked = after.get(after.size() - 1);
        System.out.println("APRES rouge → nom=" + masked.getNom() +
                ", prenom=" + masked.getPrenom() +
                ", email=" + masked.getEmail() +      // devrait être null
                ", isRouge=" + masked.isRouge());     // devrait être true
    }
}
