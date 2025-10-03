package repository;

import dto.PersonnelDto;
import entity.Personnel;

import java.util.List;

public class GestionnairePersonnel implements IActionPersonnel {

    private final IActionPersonnel personnelRepostory;

    public GestionnairePersonnel(PersonnelRepostory personnelRepostory) {
        this.personnelRepostory = personnelRepostory;
    }

    @Override
    public boolean add(PersonnelDto personnelDto) {
        return personnelRepostory.add(personnelDto);
    }

    @Override
    public boolean update(PersonnelDto personnelDto, String matricule) {
        return personnelRepostory.update(personnelDto, matricule);
    }

    @Override
    public boolean delete(String matricule) {
        return personnelRepostory.delete(matricule);
    }

    @Override
    public List<Personnel> find(String text) {
        return personnelRepostory.find(text);
    }

    @Override
    public List<Personnel> selectByCategorie(String categorie) {
        return personnelRepostory.selectByCategorie(categorie);
    }

    @Override
    public List<PersonnelDto> selectByDomaine(String domaine) {
        return personnelRepostory.selectByDomaine(domaine);
    }

    @Override
    public boolean addToRedList(String matricule) {
        return personnelRepostory.addToRedList(matricule);
    }

    @Override
    public boolean deleteToRedList(String matricule) {
        return personnelRepostory.deleteToRedList(matricule);
    }

    @Override
    public boolean isInRedList(String matricule) {
        return personnelRepostory.isInRedList(matricule);
    }
}
