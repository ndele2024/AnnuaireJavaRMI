package net;

import dbconnection.ConnexionBd;
import dto.PersonnelDto;
import entity.Categorie;
import entity.Personnel;
import repository.GestionnairePersonnel;
import repository.PersonnelRepostory;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class Server {

    public static void main(String[] args) throws IOException {
        int port = 5000;

        // Backend partagé par tous les clients (ConnexionBd ouvre/ferme à chaque appel → c’est OK)
        ConnexionBd conn = new ConnexionBd("personnel.db");
        PersonnelRepostory repo = new PersonnelRepostory(conn);
        GestionnairePersonnel service = new GestionnairePersonnel(repo);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("SERVER: démarré sur le port " + port);
            while (true) {
                Socket client = serverSocket.accept();
                new Thread(new ClientHandler(client, service)).start();
            }
        }
    }

    static class ClientHandler implements Runnable {
        private final Socket socket;
        private final GestionnairePersonnel service;
        private boolean isAdmin = false;
        private static final String ADMIN_PASSWORD = "admin123"; // simple pour le devoir

        ClientHandler(Socket socket, GestionnairePersonnel service) {
            this.socket = socket;
            this.service = service;
        }

        @Override
        public void run() {
            System.out.println("SERVER: client connecté " + socket.getRemoteSocketAddress());
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true)) {

                out.println("WELCOME|Tape HELP pour la liste des commandes.");

                String line;
                while ((line = in.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    if (line.equalsIgnoreCase("HELP")) {
                        out.println("""
                                OK|Commandes:
                                HELP
                                FIND|texte
                                CAT|ETUDIANT|AUXILLIAIRE|PROFESSEUR
                                DOMAIN|motcle
                                AUTH|motdepasse_admin
                                ADD|prenom;nom;categorie;email;phone;domaine
                                UPDATE|matricule;prenom;nom;categorie;email;phone;domaine
                                DELETE|matricule
                                RED_ADD|matricule
                                RED_REMOVE|matricule
                                QUIT
                                """);
                        continue;
                    }

                    if (line.equalsIgnoreCase("QUIT")) {
                        out.println("OK|BYE");
                        break;
                    }

                    int sep = line.indexOf('|');
                    String cmd = (sep == -1) ? line.toUpperCase() : line.substring(0, sep).toUpperCase();
                    String payload = (sep == -1) ? "" : line.substring(sep + 1);

                    try {
                        switch (cmd) {
                            // Services 1–3 (clients normaux OK)
                            case "FIND" -> {
                                List<Personnel> list = service.find(payload);
                                out.println(formatList(list));
                            }
                            case "CAT" -> {
                                List<Personnel> list = service.selectByCategorie(payload);
                                out.println(formatList(list));
                            }
                            case "DOMAIN" -> {
                                List<Personnel> list = service.selectByDomaine(payload);
                                out.println(formatList(list));
                            }

                            // Auth admin (nécessaire pour 4–8)
                            case "AUTH" -> {
                                if (payload.equals(ADMIN_PASSWORD)) {
                                    isAdmin = true;
                                    out.println("OK|ADMIN");
                                } else out.println("ERROR|BAD_PASSWORD");
                            }

                            // Services 4–8 (admin requis)
                            case "ADD" -> {
                                if (!isAdmin) { out.println("ERROR|ADMIN_ONLY"); break; }
                                out.println(handleAdd(payload) ? "OK|ADDED" : "ERROR|ADD_FAILED");
                            }
                            case "UPDATE" -> {
                                if (!isAdmin) { out.println("ERROR|ADMIN_ONLY"); break; }
                                out.println(handleUpdate(payload) ? "OK|UPDATED" : "ERROR|UPDATE_FAILED");
                            }
                            case "DELETE" -> {
                                if (!isAdmin) { out.println("ERROR|ADMIN_ONLY"); break; }
                                boolean ok = service.delete(payload);
                                out.println(ok ? "OK|DELETED" : "ERROR|DELETE_FAILED");
                            }
                            case "RED_ADD" -> {
                                if (!isAdmin) { out.println("ERROR|ADMIN_ONLY"); break; }
                                boolean ok = service.addToRedList(payload);
                                out.println(ok ? "OK|RED_ADDED" : "ERROR|RED_ADD_FAILED");
                            }
                            case "RED_REMOVE" -> {
                                if (!isAdmin) { out.println("ERROR|ADMIN_ONLY"); break; }
                                boolean ok = service.deleteToRedList(payload);
                                out.println(ok ? "OK|RED_REMOVED" : "ERROR|RED_REMOVE_FAILED");
                            }

                            default -> out.println("ERROR|UNKNOWN_CMD");
                        }
                    } catch (Exception ex) {
                        out.println("ERROR|" + ex.getMessage());
                    }
                }
            } catch (IOException e) {
                System.out.println("SERVER: erreur client " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println("SERVER: client déconnecté");
            }
        }

        private boolean handleAdd(String payload) {
            // payload = "prenom;nom;categorie;email;phone;domaine"
            String[] parts = payload.split(";", -1);
            if (parts.length < 6) return false;
            try {
                Categorie cat = Categorie.valueOf(parts[2].toUpperCase());
                PersonnelDto dto = new PersonnelDto(parts[0], parts[1], cat, parts[3], parts[4], parts[5]);
                return service.add(dto);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }

        private boolean handleUpdate(String payload) {
            // payload = "matricule;prenom;nom;categorie;email;phone;domaine"
            String[] parts = payload.split(";", -1);
            if (parts.length < 7) return false;
            try {
                String matricule = parts[0];
                Categorie cat = Categorie.valueOf(parts[3].toUpperCase());
                PersonnelDto dto = new PersonnelDto(parts[1], parts[2], cat, parts[4], parts[5], parts[6]);
                return service.update(dto, matricule);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }

        private String formatList(List<Personnel> list) {
            // Format simple: "OK|matricule,prenom,nom,categorie,email,phone,domaine,isRouge||..."
            StringBuilder sb = new StringBuilder("OK|");
            for (int i = 0; i < list.size(); i++) {
                Personnel p = list.get(i);
                sb.append(safe(p.getMatricule())).append(",")
                        .append(safe(p.getPrenom())).append(",")
                        .append(safe(p.getNom())).append(",")
                        .append(p.getCategorie() != null ? p.getCategorie().toString() : "")
                        .append(",").append(safe(p.getEmail()))
                        .append(",").append(safe(p.getPhone()))
                        .append(",").append(safe(p.getDomaine()))
                        .append(",").append(p.isRouge());
                if (i < list.size() - 1) sb.append("||");
            }
            return sb.toString();
        }

        private String safe(String s) { return s == null ? "" : s; }
    }
}
