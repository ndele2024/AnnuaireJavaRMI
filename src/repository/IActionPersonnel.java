package repository;

import dto.PersonnelDto;
import entity.Personnel;

import java.util.List;

public interface IActionPersonnel {
    boolean add(PersonnelDto personnelDto);
    boolean update(PersonnelDto personnelDto, String matricule);
    boolean delete(String matricule);
    List<Personnel> find(String text);
    List<Personnel> selectByCategorie(String categorie);
    List<PersonnelDto> selectByDomaine(String domaine);
    boolean addToRedList(String matricule);
    boolean deleteToRedList(String matricule);
    boolean isInRedList(String matricule);
}
