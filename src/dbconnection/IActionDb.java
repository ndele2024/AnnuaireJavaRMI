package dbconnection;

import dto.MembreDto;
import entity.Membre;

import java.util.List;

public interface IActionDb {
    void open();
    void closeConnection();
    int executeInsert(MembreDto membreDto);
    int executeUpdate(MembreDto membreDto, String id);
    int executeDetele(String id);
    List<Membre> executeFind(String text);
    List<Membre> executeselectByCategorie(String text);
    List<Membre> executeselectByDomaine(String text);
    int executeAddToRedList(String id);
    List<Membre> executeselectRedList();
    int executeRemoveToRedList(String id);
    boolean executeInRedList(String id);
    boolean authenticateAdmin(String password);
    boolean updatePasswordAdmin(String newPassword);
}
