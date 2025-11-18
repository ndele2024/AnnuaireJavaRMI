import dbconnection.ConnexionBd;
import net.ClientHandler;
import repository.GestionnaireMembre;
import repository.MembreRepository;
import rmi.IRmiMembreService;
import rmi.RmiMembreService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws IOException {
        final int DEFAULT_PORT = 51000;
        int port = DEFAULT_PORT;

        Scanner scanner = new Scanner(System.in);
        //Lecture et validation du port
        while (true) {
            System.out.println("Entrez le port du serveur (49152–65535) ou \nValider directement sur 'ENTREE' pour demarrer sur le port par defaut (51000) ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                port = DEFAULT_PORT;
                System.out.println("⚙️ Port par défaut sélectionné : " + DEFAULT_PORT);
                break;
            }

            try {
                port = Integer.parseInt(input);
                if (port < 49152 || port > 65535) {
                    System.out.println("Port invalide ! Veuillez saisir un nombre entre 49152 et 65535.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Entrée invalide ! Veuillez entrer un entier ou 'q' pour quitter.");
            }
        }

        // Backend partagé (ConnexionBd ouvre/ferme à chaque appel → thread-safe pour notre usage)
        ConnexionBd conn = new ConnexionBd("annuaire.db");
        MembreRepository repo = new MembreRepository(conn);
        GestionnaireMembre gestionnaireMembre = new GestionnaireMembre(repo);

        /*
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("SERVER(JSON): démarré sur le port " + port);
            while (true) {
                System.out.println("En attente des connexions clients ...");
                Socket client = serverSocket.accept();
                Thread thread = new Thread(new ClientHandler(client, gestionnaireMembre));
                thread.start();
            }
        }
         */
        try {
            System.out.println("SERVER(JSON): démarré sur le port " + port);
            IRmiMembreService rmiMembreService = new RmiMembreService(gestionnaireMembre);
            Registry registry = LocateRegistry.createRegistry(port);
            registry.rebind("RmiMembreService", rmiMembreService);
            System.out.println("En attente des connexions clients ...");
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

}