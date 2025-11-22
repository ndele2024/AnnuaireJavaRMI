package repository;

import dbconnection.ConnexionBd;
import dbconnection.IActionDb;
import dto.MembreDto;
import entity.Membre;

import java.util.List;

public class MembreRepository implements IActionMembre {

    private final IActionDb connexionBd;

    public MembreRepository(ConnexionBd connexionBd){
        this.connexionBd = connexionBd;
    }
    @Override
    public boolean add(MembreDto membreDto) {
        int res = connexionBd.executeInsert(membreDto);
        return res == 1;
    }

    @Override
    public boolean update(MembreDto membreDto, String id) {

        return connexionBd.executeUpdate(membreDto, id) == 1;
    }

    @Override
    public boolean delete(String id) {
        return connexionBd.executeDetele(id) == 1;
    }

    @Override
    public List<Membre> find(String text) {
        return connexionBd.executeFind(text.toLowerCase());
    }

    @Override
    public List<Membre> selectByCategorie(String categorie) {
        return connexionBd.executeselectByCategorie(categorie);
    }

//    @Override
//    public List<PersonnelDto> selectByDomaine(String domaine) {
//        return null;
//    }

    @Override
    public List<Membre> selectByDomaine(String domaine) {
        return connexionBd.executeselectByDomaine(domaine.toLowerCase());
    }

    @Override
    public boolean addToRedList(String id) {
        return connexionBd.executeAddToRedList(id) == 1;
    }

    @Override
    public boolean deleteToRedList(String id) {
        return connexionBd.executeRemoveToRedList(id) == 1;
    }

    @Override
    public boolean isInRedList(String id) {
        return connexionBd.executeInRedList(id);
    }

    @Override
    public List<Membre> executeselectRedList() {
        return connexionBd.executeselectRedList();
    }

    @Override
    public boolean authenticateAdmin(String password) {
        return connexionBd.authenticateAdmin(password);
    }

    @Override
    public boolean updatePasswordAdmin(String newPassword) {
        return connexionBd.updatePasswordAdmin(newPassword);
    }

}
