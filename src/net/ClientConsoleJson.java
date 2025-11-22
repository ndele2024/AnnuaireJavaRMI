package net;

import dto.MembreDto;
import entity.*;
import rmi.IRmiMembreService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ClientConsoleJson {

    public static void main(String[] args) {


        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 51000);
            IRmiMembreService rmiMembreService = (IRmiMembreService) registry.lookup("RmiMembreService");
            if(rmiMembreService.addMembre(new MembreDto("toto", "bobo", Categorie.ETUDIANT, "toto@abc", "ET001", "", ""))){
                System.out.println("Membre Ajouter avec succes : ");
            }
            if(rmiMembreService.addMembre(new MembreDto("nana", "fafa", Categorie.AUXILLIAIRE, "nana@abc", "ET002", "123456789", ""))){
                System.out.println("Membre Ajouter avec succes : ");
            }

            System.out.println("recherche des membres '...to...'");
            System.out.println(rmiMembreService.findMembre("to"));



        } catch (RemoteException | NotBoundException e) {
            e.printStackTrace();
        }
    }



}
