package repository;

import dto.PersonnelDto;
import entity.Personnel;

import java.util.List;

public interface IActionPersonnel {

    //ecriture
    boolean add(PersonnelDto personnelDto);
    boolean update(PersonnelDto personnelDto, String matricule);
    boolean delete(String matricule);

    // Lecture (services 1–3)
    List<Personnel> find(String text);
    List<Personnel> selectByCategorie(String categorie);
//    List<PersonnelDto> selectByDomaine(String domaine);
    List<Personnel> selectByDomaine(String domaine);

    // Liste rouge (services 7–8)
    boolean addToRedList(String matricule);
    boolean deleteToRedList(String matricule);
    boolean isInRedList(String matricule);
}
