import dbconnection.ConnexionBd;
import net.ClientHandler;
import repository.GestionnaireMembre;
import repository.MembreRepostory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

public class Main {

    public static void main(String[] args) throws IOException {
        int port = 5000;

        // Backend partagé (ConnexionBd ouvre/ferme à chaque appel → thread-safe pour notre usage)
        ConnexionBd conn = new ConnexionBd("annuaire.db");
        MembreRepostory repo = new MembreRepostory(conn);
        GestionnaireMembre service = new GestionnaireMembre(repo);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("SERVER(JSON): démarré sur le port " + port);
            while (true) {
                System.out.println("En attente des connexions clients ...");
                Socket client = serverSocket.accept();
                Thread thread = new Thread(new ClientHandler(client, service));
                thread.start();
            }
        }
    }

}