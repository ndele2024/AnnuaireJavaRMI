package repository;

import dbconnection.ConnexionBd;
import dbconnection.IActionDb;
import dto.PersonnelDto;
import entity.Personnel;

import java.util.List;

public class PersonnelRepostory implements IActionPersonnel {

    private final IActionDb connexionBd;

    public PersonnelRepostory(ConnexionBd connexionBd){
        this.connexionBd = connexionBd;
    }
    @Override
    public boolean add(PersonnelDto personnelDto) {
        int res = connexionBd.executeInsert(personnelDto);
        return res == 1;
    }

    @Override
    public boolean update(PersonnelDto personnelDto, String matricule) {

        return connexionBd.executeUpdate(personnelDto, matricule) == 1;
    }

    @Override
    public boolean delete(String matricule) {
        return connexionBd.executeDetele(matricule) == 1;
    }

    @Override
    public List<Personnel> find(String text) {
        return connexionBd.executeFind(text.toLowerCase());
    }

    @Override
    public List<Personnel> selectByCategorie(String categorie) {
        return connexionBd.executeselectByCategorie(categorie);
    }

//    @Override
//    public List<PersonnelDto> selectByDomaine(String domaine) {
//        return null;
//    }

    @Override
    public List<Personnel> selectByDomaine(String domaine) {
        return connexionBd.executeselectByDomaine(domaine.toLowerCase());
    }


//    @Override
//    public boolean addToRedList(String matricule) {
//        return false;
//    }
//
//    @Override
//    public boolean deleteToRedList(String matricule) {
//        return false;
//    }
//
//    @Override
//    public boolean isInRedList(String matricule) {
//        return false;
//    }

    @Override
    public boolean addToRedList(String matricule) {
        return connexionBd.executeAddToRedList(matricule) == 1;
    }

    @Override
    public boolean deleteToRedList(String matricule) {
        return connexionBd.executeRemoveToRedList(matricule) == 1;
    }

    @Override
    public boolean isInRedList(String matricule) {
        return connexionBd.executeInRedList(matricule);
    }

}
