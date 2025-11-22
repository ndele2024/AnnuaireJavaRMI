package repository;

import dto.MembreDto;
import entity.Membre;

import java.util.List;

public interface IActionMembre {

    //ecriture
    boolean add(MembreDto membreDto);
    boolean update(MembreDto membreDto, String matricule);
    boolean delete(String matricule);

    // Lecture (services 1–3)
    List<Membre> find(String text);
    List<Membre> selectByCategorie(String categorie);
//    List<PersonnelDto> selectByDomaine(String domaine);
    List<Membre> selectByDomaine(String domaine);

    // Liste rouge (services 7–8)
    boolean addToRedList(String matricule);
    boolean deleteToRedList(String matricule);
    boolean isInRedList(String matricule);
    List<Membre> executeselectRedList();
    boolean authenticateAdmin(String password);
    boolean updatePasswordAdmin(String newPassword);
}
