package net;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ClientConsole {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5000;

        try (Socket s = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()), true);
             Scanner sc = new Scanner(System.in)) {

            System.out.println(in.readLine()); // WELCOME
            printHelp();

            while (true) {
                System.out.print("> ");
                String line = sc.nextLine();
                out.println(line);
                String resp = in.readLine(); // une ligne par réponse
                if (resp == null) break;
                System.out.println(resp);
                if (line.equalsIgnoreCase("QUIT")) break;
            }
        } catch (IOException e) {
            System.out.println("Client: impossible de se connecter au serveur (" + e.getMessage() + ")");
        }
    }

    private static void printHelp() {
        System.out.println("""
                Commandes:
                  HELP
                  FIND|texte
                  CAT|ETUDIANT|AUXILLIAIRE|PROFESSEUR
                  DOMAIN|motcle
                  AUTH|admin123
                  ADD|prenom;nom;categorie;email;phone;domaine
                  UPDATE|matricule;prenom;nom;categorie;email;phone;domaine
                  DELETE|matricule
                  RED_ADD|matricule
                  RED_REMOVE|matricule
                  QUIT
                """);
    }
}
