package repository;

import dto.PersonnelDto;
import entity.Personnel;

import java.util.List;
import java.util.ArrayList;
import entity.Categorie;


public class GestionnairePersonnel implements IActionPersonnel {

    private final IActionPersonnel personnelRepostory;

    public GestionnairePersonnel(PersonnelRepostory personnelRepostory) {
        this.personnelRepostory = personnelRepostory;
    }

    private java.util.List<entity.Personnel> applyRedListPolicy(java.util.List<entity.Personnel> raw) {
        java.util.List<entity.Personnel> out = new ArrayList<>();
        for (entity.Personnel p : raw) {
            if (p.isRouge()) {
                // On masque TOUT sauf nom et prénom
                entity.Personnel masked = new entity.Personnel();
                masked.setPrenom(p.getPrenom());
                masked.setNom(p.getNom());
                masked.setRouge(true); // pour que l’UI/console sache qu’il est “liste rouge”
                out.add(masked);
            } else {
                out.add(p); // pas sur liste rouge → on renvoie toutes les infos
            }
        }
        return out;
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

//    @Override
//    public List<Personnel> find(String text) {
//        return personnelRepostory.find(text);
//    }
//
//    @Override
//    public List<Personnel> selectByCategorie(String categorie) {
//        return personnelRepostory.selectByCategorie(categorie);
//    }
//
////    @Override
////    public List<PersonnelDto> selectByDomaine(String domaine) {
////        return personnelRepostory.selectByDomaine(domaine);
////    }
//
//    @Override
//    public List<Personnel> selectByDomaine(String domaine) {
//        return personnelRepostory.selectByDomaine(domaine);
//    }

@Override
public java.util.List<entity.Personnel> find(String text) {
    return applyRedListPolicy(personnelRepostory.find(text));
}

    @Override
    public java.util.List<entity.Personnel> selectByCategorie(String categorie) {
        return applyRedListPolicy(personnelRepostory.selectByCategorie(categorie));
    }

    @Override
    public java.util.List<entity.Personnel> selectByDomaine(String domaine) {
        // 1) on récupère depuis la BD
        java.util.List<entity.Personnel> list = personnelRepostory.selectByDomaine(domaine);
        // 2) L’énoncé demande “Lister les PROFESSEURS d’un domaine” → on filtre
        java.util.List<entity.Personnel> profsOnly = new ArrayList<>();
        for (entity.Personnel p : list) {
            if (p.getCategorie() == Categorie.PROFESSEUR) {
                profsOnly.add(p);
            }
        }
        // 3) on applique la règle “liste rouge”
        return applyRedListPolicy(profsOnly);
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
