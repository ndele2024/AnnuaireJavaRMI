package net;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dto.MembreDto;
import entity.*;
import repository.GestionnaireMembre;

import java.io.*;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final GestionnaireMembre service;
    private boolean isAdmin = false; // état par connexion
    private static final String ADMIN_PASSWORD = "admin123";
    private final Gson gson = new Gson();

    public ClientHandler(Socket socket, GestionnaireMembre service) {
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
            boolean disconnect = false;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                Response resp;
                try {
                    // 1) Parse la requête JSON en objet Request { type, data }
                    System.out.println("line:"+line);
                    Request req = gson.fromJson(line, Request.class);
                    System.out.println(req.getData());
                    System.out.println(req.getType()); System.out.println(req.getData());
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
                                    List<Membre> list = service.find(q);
                                    resp = new Response(ResponseType.OK, gson.toJson(list));
                                }
                                case "CAT" -> {
                                    String cat = payload.has("categorie") ? payload.get("categorie").getAsString() : "";
                                    List<Membre> list = service.selectByCategorie(cat);
                                    resp = new Response(ResponseType.OK, gson.toJson(list));
                                }
                                case "DOMAIN" -> {
                                    String q = payload.has("q") ? payload.get("q").getAsString() : "";
                                    List<Membre> list = service.selectByDomaine(q);
                                    resp = new Response(ResponseType.OK, gson.toJson(list));
                                }
                                case "REDLIST" -> {
                                    List<Membre> list = service.executeselectRedList();
                                    resp = new Response(ResponseType.OK, gson.toJson(list));
                                }
                                default -> resp = new Response(ResponseType.ERROR, "Unknown GET op");

                            }
                        }
                        case POST -> {
                            switch (op) {
                                case "AUTH" -> {
                                    String pwd = payload.has("password") ? payload.get("password").getAsString() : "";
                                    System.out.println("password : "+pwd);
                                    if (ADMIN_PASSWORD.equals(pwd)) {
                                        isAdmin = true;
                                        resp = new Response(ResponseType.OK, "ADMIN");
                                    } else {
                                        resp = new Response(ResponseType.ERROR, "BAD_PASSWORD");
                                    }
                                }
                                case "ADD" -> {
                                    if (!isAdmin) { resp = adminOnly(); break; }
                                    MembreDto dto = dtoFromPayload(payload);
                                    boolean ok = service.add(dto);
                                    resp = ok ? new Response(ResponseType.OK, "ADDED")
                                            : new Response(ResponseType.ERROR, "ADD_FAILED");
                                }
                                case "RED_ADD" -> {
                                    if (!isAdmin) { resp = adminOnly(); break; }
                                    String id = payload.get("id").getAsString();
                                    boolean ok = service.addToRedList(id);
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
                            String id = payload.get("id").getAsString();
                            MembreDto dto = dtoFromPayload(payload);
                            boolean ok = service.update(dto, id);
                            resp = ok ? new Response(ResponseType.OK, "UPDATED")
                                    : new Response(ResponseType.ERROR, "UPDATE_FAILED");
                        }
                        case DELETE -> {
                            // Deux DELETE possibles: supprimer un personnel, ou retirer de la liste rouge
                            if (!isAdmin) { resp = adminOnly(); break; }
                            switch (op) {
                                case "DELETE" -> {
                                    String id = payload.get("id").getAsString();
                                    boolean ok = service.delete(id);
                                    resp = ok ? new Response(ResponseType.OK, "DELETED")
                                            : new Response(ResponseType.ERROR, "DELETE_FAILED");
                                }
                                case "RED_REMOVE" -> {
                                    String id = payload.get("id").getAsString();
                                    boolean ok = service.deleteToRedList(id); // nom conforme à ton repo
                                    resp = ok ? new Response(ResponseType.OK, "RED_REMOVED")
                                            : new Response(ResponseType.ERROR, "RED_REMOVE_FAILED");
                                }
                                default -> resp = new Response(ResponseType.ERROR, "Unknown DELETE op");
                            }
                        }
                        case DISCONNECT -> {
                            disconnect = true;
                            resp = new Response(ResponseType.OK, "DISCONNECT");
                            System.out.println("Client deconnecté");
                        }
                        default -> resp = new Response(ResponseType.ERROR, "Unsupported method");
                    }
                } catch (Exception ex) {
                    resp = new Response(ResponseType.ERROR, ex.getMessage());
                }

                // 4) Répondre en JSON
                out.println(gson.toJson(resp));
                if (disconnect) {
                    socket.close();
                    Thread.currentThread().interrupt();
                }
            }

        } catch (IOException e) {
            System.out.println("SERVER(JSON): erreur client " + e.getMessage());
        } finally {
            try {
                socket.close();
                Thread.currentThread().interrupt();
            } catch (IOException ignored) {}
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

    private MembreDto dtoFromPayload(JsonObject p) {
        // champs attendus: prenom, nom, categorie, email, phone, domaine
        String prenom = p.has("prenom") ? p.get("prenom").getAsString() : "";
        String nom = p.has("nom") ? p.get("nom").getAsString() : "";
        String cat = p.has("categorie") ? p.get("categorie").getAsString() : "";
        String email = p.has("email") ? p.get("email").getAsString() : "";
        String matricule = p.has("matricule") ? p.get("matricule").getAsString() : "";
        String phone = p.has("phone") ? p.get("phone").getAsString() : "";
        String domaine = p.has("domaine") ? p.get("domaine").getAsString() : "";

        Categorie c = Categorie.valueOf(cat.toUpperCase()); // lève une exception si invalide
        return new MembreDto(prenom, nom, c, email, matricule, phone, domaine);
    }
}
