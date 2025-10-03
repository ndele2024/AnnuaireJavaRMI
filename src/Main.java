import dbconnection.ConnexionBd;
import dto.PersonnelDto;
import entity.Categorie;
import repository.GestionnairePersonnel;
import repository.PersonnelRepostory;

public class Main {
    public static void main(String[] args) {
        ConnexionBd conn = new ConnexionBd("personnel.db");
        PersonnelRepostory personnelRepostory = new PersonnelRepostory(conn);
        GestionnairePersonnel gestionnairePersonnel = new GestionnairePersonnel(personnelRepostory);

        //gestionnairePersonnel.add(new PersonnelDto("WOWO", "NONO", Categorie.ETUDIANT, "nono@bd", "123456789", "Finance"));
        System.out.println(gestionnairePersonnel.delete(""));
        System.out.println(gestionnairePersonnel.find("nono"));
    }

}