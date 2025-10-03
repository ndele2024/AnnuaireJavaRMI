package dbconnection;

import dto.PersonnelDto;
import entity.Personnel;

import java.util.List;

public interface IActionDb {
    void open();
    void closeConnection();
    int executeInsert(PersonnelDto personnelDto);
    int executeUpdate(PersonnelDto personnelDto, String matricule);
    int executeDetele(String matricule);
    List<Personnel> executeFind(String text);
    List<Personnel> executeselectByCategorie(String text);
    List<Personnel> executeselectByDomaine(String text);
    int executeAddToRedList(String matricule);
    int executeRemoveToRedList(String matricule);
    boolean executeInRedList(String matricule);
}
