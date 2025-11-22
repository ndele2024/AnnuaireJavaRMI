package rmi;

import dto.MembreDto;
import entity.Membre;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IRmiMembreService extends Remote {
    List<Membre> findMembre(String searchText) throws RemoteException;
    List<Membre> getByCategorie(String categorie) throws RemoteException;
    List<Membre> getByBomaine(String domaine) throws RemoteException;
    List<Membre> getRedListMembre() throws RemoteException;
    boolean authenticateAdmin(String password) throws RemoteException;
    boolean addMembre(MembreDto membreDto) throws RemoteException;
    boolean addMembreToRedList(String id) throws RemoteException;
    boolean updateMembre(MembreDto membreDto, String id) throws RemoteException;
    boolean deleteMembre(String id) throws RemoteException;
    boolean removeToRedList(String id) throws RemoteException;
    boolean updatePasswordAdmin(String newPassword) throws RemoteException;
}
