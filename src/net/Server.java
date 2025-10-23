package net;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dbconnection.ConnexionBd;
import dto.MembreDto;
import entity.*;
import entity.Membre;
import repository.GestionnaireMembre;
import repository.MembreRepostory;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class Server {

    public static void main(String[] args) throws IOException {
        int port = 5000;

        // Backend partagé (ConnexionBd ouvre/ferme à chaque appel → thread-safe pour notre usage)
        ConnexionBd conn = new ConnexionBd("annuaire.db");
        MembreRepostory repo = new MembreRepostory(conn);
        GestionnaireMembre service = new GestionnaireMembre(repo);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("SERVER(JSON): démarré sur le port " + port);
            while (true) {
                Socket client = serverSocket.accept();
                Thread thread = new Thread(new ClientHandler(client, service));
                thread.start();

            }
        }
    }



}
