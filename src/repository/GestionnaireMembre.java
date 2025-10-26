package repository;

import dto.MembreDto;
import entity.Membre;

import java.util.ArrayList;
import java.util.List;


public class GestionnaireMembre implements IActionPersonnel {

    private final IActionPersonnel personnelRepostory;

    public GestionnaireMembre(MembreRepostory membreRepostory) {
        this.personnelRepostory = membreRepostory;
    }

    private java.util.List<Membre> applyRedListPolicy(java.util.List<Membre> raw) {
        java.util.List<Membre> out = new ArrayList<>();
        for (Membre p : raw) {
            if (p.isRouge()) {
                // On masque TOUT sauf nom et prénom
                Membre masked = new Membre();
                masked.setPrenom(p.getPrenom());
                masked.setNom(p.getNom());
                masked.setId("Liste rouge");
                masked.setEmail("-");
                masked.setMatricule("-");
                masked.setDomaine("-");
                masked.setPhone("-");
                masked.setRouge(true); // pour que l’UI/console sache qu’il est “liste rouge”
                out.add(masked);
            } else {
                out.add(p); // pas sur liste rouge → on renvoie toutes les infos
            }
        }
        return out;
    }


    @Override
    public boolean add(MembreDto membreDto) {
        return personnelRepostory.add(membreDto);
    }

    @Override
    public boolean update(MembreDto membreDto, String id) {
        return personnelRepostory.update(membreDto, id);
    }

    @Override
    public boolean delete(String id) {
        return personnelRepostory.delete(id);
    }

    @Override
    public java.util.List<Membre> find(String text) {
        return applyRedListPolicy(personnelRepostory.find(text));
    }

    @Override
    public java.util.List<Membre> selectByCategorie(String categorie) {
        return applyRedListPolicy(personnelRepostory.selectByCategorie(categorie));
    }

    @Override
    public java.util.List<Membre> selectByDomaine(String domaine) {
        // 1) on récupère depuis la BD
        java.util.List<Membre> list = personnelRepostory.selectByDomaine(domaine);
        // 2) on applique la règle “liste rouge”
        return applyRedListPolicy(list);
    }

    @Override
    public boolean addToRedList(String id) {
        return personnelRepostory.addToRedList(id);
    }

    @Override
    public boolean deleteToRedList(String id) {
        return personnelRepostory.deleteToRedList(id);
    }

    @Override
    public boolean isInRedList(String id) {
        return personnelRepostory.isInRedList(id);
    }

    @Override
    public List<Membre> executeselectRedList() {
        return personnelRepostory.executeselectRedList();
    }

}
