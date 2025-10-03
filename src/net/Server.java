package net;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dbconnection.ConnexionBd;
import dto.PersonnelDto;
import entity.Categorie;
import entity.Personnel;
import entity.Request;
import entity.RequestType;
import entity.Response;
import entity.ResponseType;
import repository.GestionnairePersonnel;
import repository.PersonnelRepostory;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class Server {

    public static void main(String[] args) throws IOException {
        int port = 5000;

        // Backend partagé (ConnexionBd ouvre/ferme à chaque appel → thread-safe pour notre usage)
        ConnexionBd conn = new ConnexionBd("personnel.db");
        PersonnelRepostory repo = new PersonnelRepostory(conn);
        GestionnairePersonnel service = new GestionnairePersonnel(repo);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("SERVER(JSON): démarré sur le port " + port);
            while (true) {
                Socket client = serverSocket.accept();
                new Thread(new ClientHandler(client, service)).start();
            }
        }
    }

    static class ClientHandler implements Runnable {
        private final Socket socket;
        private final GestionnairePersonnel service;
        private boolean isAdmin = false; // état par connexion
        private static final String ADMIN_PASSWORD = "admin123";
        private final Gson gson = new Gson();

        ClientHandler(Socket socket, GestionnairePersonnel service) {
            this.socket = socket;
            this.service = service;
        }

        @Override
        public void run() {
            System.out.println("SERVER(JSON): client connecté " + socket.getRemoteSocketAddress());
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true)) {

                // On envoie une "réponse" de bienvenue en JSON pour signaler que le protocole est JSON
                out.println(gson.toJson(new Response(ResponseType.OK, "WELCOME_JSON")));

                String line;
                while ((line = in.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    Response resp;
                    try {
                        // 1) Parse la requête JSON en objet Request { type, data }
                        Request req = gson.fromJson(line, Request.class);
                        if (req == null || req.getType() == null) {
                            resp = new Response(ResponseType.ERROR, "Bad request");
                            out.println(gson.toJson(resp));
                            continue;
                        }

                        // 2) La propriété data contient un JSON stringifié avec un champ "op"
                        //    Exemple côté client:
                        //    {"type":"GET","data":"{\"op\":\"FIND\",\"q\":\"Alice\"}"}
                        JsonObject payload = parseData(req.getData());

                        String op = payload.has("op") ? payload.get("op").getAsString().toUpperCase() : "";

                        // 3) Route suivant le type + op
                        switch (req.getType()) {
                            case GET -> {
                                switch (op) {
                                    case "FIND" -> {
                                        String q = payload.has("q") ? payload.get("q").getAsString() : "";
                                        List<Personnel> list = service.find(q);
                                        resp = new Response(ResponseType.OK, gson.toJson(list));
                                    }
                                    case "CAT" -> {
                                        String cat = payload.has("categorie") ? payload.get("categorie").getAsString() : "";
                                        List<Personnel> list = service.selectByCategorie(cat);
                                        resp = new Response(ResponseType.OK, gson.toJson(list));
                                    }
                                    case "DOMAIN" -> {
                                        String q = payload.has("q") ? payload.get("q").getAsString() : "";
                                        List<Personnel> list = service.selectByDomaine(q);
                                        resp = new Response(ResponseType.OK, gson.toJson(list));
                                    }
                                    default -> resp = new Response(ResponseType.ERROR, "Unknown GET op");
                                }
                            }
                            case POST -> {
                                switch (op) {
                                    case "AUTH" -> {
                                        String pwd = payload.has("password") ? payload.get("password").getAsString() : "";
                                        if (ADMIN_PASSWORD.equals(pwd)) {
                                            isAdmin = true;
                                            resp = new Response(ResponseType.OK, "ADMIN");
                                        } else {
                                            resp = new Response(ResponseType.ERROR, "BAD_PASSWORD");
                                        }
                                    }
                                    case "ADD" -> {
                                        if (!isAdmin) { resp = adminOnly(); break; }
                                        PersonnelDto dto = dtoFromPayload(payload);
                                        boolean ok = service.add(dto);
                                        resp = ok ? new Response(ResponseType.OK, "ADDED")
                                                : new Response(ResponseType.ERROR, "ADD_FAILED");
                                    }
                                    case "RED_ADD" -> {
                                        if (!isAdmin) { resp = adminOnly(); break; }
                                        String matricule = payload.get("matricule").getAsString();
                                        boolean ok = service.addToRedList(matricule);
                                        resp = ok ? new Response(ResponseType.OK, "RED_ADDED")
                                                : new Response(ResponseType.ERROR, "RED_ADD_FAILED");
                                    }
                                    default -> resp = new Response(ResponseType.ERROR, "Unknown POST op");
                                }
                            }
                            case PUT -> {
                                if (!"UPDATE".equals(op)) {
                                    resp = new Response(ResponseType.ERROR, "Unknown PUT op");
                                    break;
                                }
                                if (!isAdmin) { resp = adminOnly(); break; }
                                String matricule = payload.get("matricule").getAsString();
                                PersonnelDto dto = dtoFromPayload(payload);
                                boolean ok = service.update(dto, matricule);
                                resp = ok ? new Response(ResponseType.OK, "UPDATED")
                                        : new Response(ResponseType.ERROR, "UPDATE_FAILED");
                            }
                            case DELETE -> {
                                // Deux DELETE possibles: supprimer un personnel, ou retirer de la liste rouge
                                if (!isAdmin) { resp = adminOnly(); break; }
                                switch (op) {
                                    case "DELETE" -> {
                                        String matricule = payload.get("matricule").getAsString();
                                        boolean ok = service.delete(matricule);
                                        resp = ok ? new Response(ResponseType.OK, "DELETED")
                                                : new Response(ResponseType.ERROR, "DELETE_FAILED");
                                    }
                                    case "RED_REMOVE" -> {
                                        String matricule = payload.get("matricule").getAsString();
                                        boolean ok = service.deleteToRedList(matricule); // nom conforme à ton repo
                                        resp = ok ? new Response(ResponseType.OK, "RED_REMOVED")
                                                : new Response(ResponseType.ERROR, "RED_REMOVE_FAILED");
                                    }
                                    default -> resp = new Response(ResponseType.ERROR, "Unknown DELETE op");
                                }
                            }
                            default -> resp = new Response(ResponseType.ERROR, "Unsupported method");
                        }
                    } catch (Exception ex) {
                        resp = new Response(ResponseType.ERROR, ex.getMessage());
                    }

                    // 4) Répondre en JSON
                    out.println(gson.toJson(resp));
                }

            } catch (IOException e) {
                System.out.println("SERVER(JSON): erreur client " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println("SERVER(JSON): client déconnecté");
            }
        }

        private JsonObject parseData(String data) {
            if (data == null || data.isEmpty()) return new JsonObject();
            return JsonParser.parseString(data).getAsJsonObject();
        }

        private Response adminOnly() {
            return new Response(ResponseType.ERROR, "ADMIN_ONLY");
        }

        private PersonnelDto dtoFromPayload(JsonObject p) {
            // champs attendus: prenom, nom, categorie, email, phone, domaine
            String prenom = p.has("prenom") ? p.get("prenom").getAsString() : "";
            String nom = p.has("nom") ? p.get("nom").getAsString() : "";
            String cat = p.has("categorie") ? p.get("categorie").getAsString() : "";
            String email = p.has("email") ? p.get("email").getAsString() : "";
            String phone = p.has("phone") ? p.get("phone").getAsString() : "";
            String domaine = p.has("domaine") ? p.get("domaine").getAsString() : "";

            Categorie c = Categorie.valueOf(cat.toUpperCase()); // lève une exception si invalide
            return new PersonnelDto(prenom, nom, c, email, phone, domaine);
        }
    }
}
