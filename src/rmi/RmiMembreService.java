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
    public List<Membre> findMembre(String searchText) throws RemoteException  {
        return gestionnaireMembre.find(searchText);
    }

    @Override
    public List<Membre> getByCategorie(String categorie) throws RemoteException {
        return gestionnaireMembre.selectByCategorie(categorie);
    }

    @Override
    public List<Membre> getByBomaine(String domaine) throws RemoteException {
        return gestionnaireMembre.selectByDomaine(domaine);
    }

    @Override
    public List<Membre> getRedListMembre() throws RemoteException {
        return gestionnaireMembre.executeselectRedList();
    }

    @Override
    public boolean authenticateAdmin(String password) {
        return gestionnaireMembre.authenticateAdmin(password);
    }

    @Override
    public boolean addMembre(MembreDto membreDto) throws RemoteException {
        return gestionnaireMembre.add(membreDto);
    }

    @Override
    public boolean addMembreToRedList(String id) throws RemoteException {
        return gestionnaireMembre.addToRedList(id);
    }

    @Override
    public boolean updateMembre(MembreDto membreDto, String id) throws RemoteException {
        return gestionnaireMembre.update(membreDto, id);
    }

    @Override
    public boolean deleteMembre(String id) throws RemoteException {
        return gestionnaireMembre.delete(id);
    }

    @Override
    public boolean removeToRedList(String id) throws RemoteException {
        return gestionnaireMembre.deleteToRedList(id);
    }

    @Override
    public boolean updatePasswordAdmin(String s) throws RemoteException {
        return gestionnaireMembre.updatePasswordAdmin(s);
    }
}
