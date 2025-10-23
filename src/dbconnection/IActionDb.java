package dbconnection;

import dto.MembreDto;
import entity.Membre;

import java.util.List;

public interface IActionDb {
    void open();
    void closeConnection();
    int executeInsert(MembreDto membreDto);
    int executeUpdate(MembreDto membreDto, String matricule);
    int executeDetele(String matricule);
    List<Membre> executeFind(String text);
    List<Membre> executeselectByCategorie(String text);
    List<Membre> executeselectByDomaine(String text);
    int executeAddToRedList(String matricule);
    int executeRemoveToRedList(String matricule);
    boolean executeInRedList(String matricule);
}
