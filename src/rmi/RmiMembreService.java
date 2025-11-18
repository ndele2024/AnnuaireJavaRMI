package rmi;

import dto.MembreDto;
import entity.Membre;
import repository.GestionnaireMembre;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class RmiMembreService extends UnicastRemoteObject implements IRmiMembreService {

    private GestionnaireMembre gestionnaireMembre;

    public RmiMembreService(GestionnaireMembre gestionnaireMembre) throws RemoteException {
        super();
        this.gestionnaireMembre = gestionnaireMembre;
    }

    @Override
    public List<Membre> findMembre(String searchText)  {
        return gestionnaireMembre.find(searchText);
    }

    @Override
    public List<Membre> getByCategorie(String categorie) {
        return gestionnaireMembre.selectByCategorie(categorie);
    }

    @Override
    public List<Membre> getByBomaine(String domaine) {
        return gestionnaireMembre.selectByDomaine(domaine);
    }

    @Override
    public List<Membre> getRedListMembre() {
        return gestionnaireMembre.executeselectRedList();
    }

    @Override
    public boolean authenticateAdmin(String password) {
        return gestionnaireMembre.authenticateAdmin(password);
    }

    @Override
    public boolean addMembre(MembreDto membreDto) {
        return gestionnaireMembre.add(membreDto);
    }

    @Override
    public boolean addMembreToRedList(String id) {
        return gestionnaireMembre.addToRedList(id);
    }

    @Override
    public boolean updateMembre(MembreDto membreDto, String id) {
        return gestionnaireMembre.update(membreDto, id);
    }

    @Override
    public boolean deleteMembre(String id) {
        return gestionnaireMembre.delete(id);
    }

    @Override
    public boolean removeToRedList(String id) {
        return gestionnaireMembre.deleteToRedList(id);
    }
}
