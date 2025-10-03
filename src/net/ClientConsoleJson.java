package net;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import entity.Personnel;
import entity.Request;
import entity.RequestType;
import entity.Response;
import entity.ResponseType;

import java.io.*;
import java.lang.reflect.Type;
import java.net.Socket;
import java.util.*;

public class ClientConsoleJson {

    public static void main(String[] args) {
        String host = "localhost";
        int port = 5000;
        Gson gson = new Gson();
        Type listPersonnelType = new TypeToken<List<Personnel>>(){}.getType();

        try (Socket s = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()), true);
             Scanner sc = new Scanner(System.in)) {

            // message de bienvenue du serveur (JSON)
            String welcome = in.readLine();
            System.out.println("SERVER> " + welcome);
            printHelp();

            boolean running = true;
            while (running) {
                System.out.print("> ");
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                // commandes "simples" côté utilisateur
                String upper = line.toUpperCase(Locale.ROOT);

                // quitter proprement
                if (upper.equals("QUIT")) {
                    running = false;
                    break;
                }
                if (upper.equals("HELP")) {
                    printHelp();
                    continue;
                }

                // on convertit la commande utilisateur -> Request JSON
                Request req = null;

                try {
                    if (upper.startsWith("FIND|")) {
                        String q = line.substring(5);
                        req = RequestBuilder.getFind(q);
                    } else if (upper.startsWith("CAT|")) {
                        // IMPORTANT: le backend compare en lower case
                        String cat = line.substring(4).trim().toLowerCase(Locale.ROOT);
                        req = RequestBuilder.getCat(cat);
                    } else if (upper.startsWith("DOMAIN|")) {
                        String q = line.substring(7);
                        req = RequestBuilder.getDomain(q);
                    } else if (upper.startsWith("AUTH|")) {
                        String pwd = line.substring(5);
                        req = RequestBuilder.postAuth(pwd);
                    } else if (upper.startsWith("ADD|")) {
                        // ADD|prenom;nom;categorie;email;phone;domaine
                        String[] p = line.substring(4).split(";", -1);
                        if (p.length < 6) { System.out.println("ERR> format: ADD|prenom;nom;categorie;email;phone;domaine"); continue; }
                        req = RequestBuilder.postAdd(p[0], p[1], p[2], p[3], p[4], p[5]);
                    } else if (upper.startsWith("UPDATE|")) {
                        // UPDATE|matricule;prenom;nom;categorie;email;phone;domaine
                        String[] p = line.substring(7).split(";", -1);
                        if (p.length < 7) { System.out.println("ERR> format: UPDATE|matricule;prenom;nom;categorie;email;phone;domaine"); continue; }
                        req = RequestBuilder.putUpdate(p[0], p[1], p[2], p[3], p[4], p[5], p[6]);
                    } else if (upper.startsWith("DELETE|")) {
                        String matricule = line.substring(7).trim();
                        req = RequestBuilder.delDelete(matricule);
                    } else if (upper.startsWith("RED_ADD|")) {
                        String matricule = line.substring(8).trim();
                        req = RequestBuilder.postRedAdd(matricule);
                    } else if (upper.startsWith("RED_REMOVE|")) {
                        String matricule = line.substring(11).trim();
                        req = RequestBuilder.delRedRemove(matricule);
                    } else {
                        System.out.println("ERR> commande inconnue. Tape HELP");
                        continue;
                    }

                    // envoyer la requête JSON
                    String reqJson = gson.toJson(req);
                    out.println(reqJson);

                    // lire la réponse JSON
                    String respJson = in.readLine();
                    if (respJson == null) { System.out.println("ERR> connexion fermée par le serveur"); break; }

                    Response resp = gson.fromJson(respJson, Response.class);
                    if (resp.getType() == ResponseType.OK) {
                        // si data est une liste JSON, on l’affiche joliment
                        String data = resp.getData();
                        if (data != null && data.trim().startsWith("[")) {
                            List<Personnel> list = gson.fromJson(data, listPersonnelType);
                            printList(list);
                        } else {
                            System.out.println("OK> " + (data == null ? "" : data));
                        }
                    } else {
                        System.out.println("ERROR> " + resp.getData());
                    }

                } catch (Exception ex) {
                    System.out.println("ERR> " + ex.getMessage());
                }
            }

            System.out.println("Client: bye.");

        } catch (IOException e) {
            System.out.println("Client: impossible de se connecter au serveur (" + e.getMessage() + ")");
        }
    }

    private static void printHelp() {
        System.out.println("""
                Commandes (JSON):
                  HELP
                  QUIT
                  FIND|texte
                  CAT|etudiant|auxilliaire|professeur
                  DOMAIN|motcle
                  AUTH|admin123
                  ADD|prenom;nom;categorie;email;phone;domaine
                  UPDATE|matricule;prenom;nom;categorie;email;phone;domaine
                  DELETE|matricule
                  RED_ADD|matricule
                  RED_REMOVE|matricule
                """);
    }

    private static void printList(List<Personnel> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("OK> (aucun résultat)");
            return;
        }
        for (Personnel p : list) {
            String line = String.join(" | ",
                    nullToEmpty(p.getMatricule()),
                    (nullToEmpty(p.getPrenom()) + " " + nullToEmpty(p.getNom())).trim(),
                    p.getCategorie() != null ? p.getCategorie().toString() : "",
                    nullToEmpty(p.getEmail()),
                    nullToEmpty(p.getPhone()),
                    nullToEmpty(p.getDomaine()),
                    p.isRouge() ? "ROUGE" : ""
            );
            System.out.println(" - " + line);
        }
    }

    private static String nullToEmpty(String s) { return s == null ? "" : s; }

    // --------- petits helpers pour construire les Request JSON ---------

    static class RequestBuilder {
        private static final Gson gson = new Gson();

        static Request getFind(String q) {
            Map<String,Object> data = Map.of("op","FIND","q", q);
            return make(RequestType.GET, data);
        }

        static Request getCat(String categorieLower) {
            Map<String,Object> data = Map.of("op","CAT","categorie", categorieLower);
            return make(RequestType.GET, data);
        }

        static Request getDomain(String q) {
            Map<String,Object> data = Map.of("op","DOMAIN","q", q);
            return make(RequestType.GET, data);
        }

        static Request postAuth(String pwd) {
            Map<String,Object> data = Map.of("op","AUTH","password", pwd);
            return make(RequestType.POST, data);
        }

        static Request postAdd(String prenom, String nom, String categorie, String email, String phone, String domaine) {
            Map<String,Object> data = new LinkedHashMap<>();
            data.put("op","ADD");
            data.put("prenom", prenom);
            data.put("nom", nom);
            data.put("categorie", categorie); // ex: PROFESSEUR / ETUDIANT / AUXILLIAIRE
            data.put("email", email);
            data.put("phone", phone);
            data.put("domaine", domaine);
            return make(RequestType.POST, data);
        }

        static Request putUpdate(String matricule, String prenom, String nom, String categorie, String email, String phone, String domaine) {
            Map<String,Object> data = new LinkedHashMap<>();
            data.put("op","UPDATE");
            data.put("matricule", matricule);
            data.put("prenom", prenom);
            data.put("nom", nom);
            data.put("categorie", categorie);
            data.put("email", email);
            data.put("phone", phone);
            data.put("domaine", domaine);
            return make(RequestType.PUT, data);
        }

        static Request delDelete(String matricule) {
            Map<String,Object> data = Map.of("op","DELETE","matricule", matricule);
            return make(RequestType.DELETE, data);
        }

        static Request delRedRemove(String matricule) {
            Map<String,Object> data = Map.of("op","RED_REMOVE","matricule", matricule);
            return make(RequestType.DELETE, data);
        }

        static Request postRedAdd(String matricule) {
            Map<String,Object> data = Map.of("op","RED_ADD","matricule", matricule);
            return make(RequestType.POST, data);
        }

        private static Request make(RequestType type, Map<String, Object> dataMap) {
            Request r = new Request();
            r.setType(type);
            r.setData(gson.toJson(dataMap)); // le serveur s'attend à un JSON encodé dans 'data'
            return r;
        }
    }
}
