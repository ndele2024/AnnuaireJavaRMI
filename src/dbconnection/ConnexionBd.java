package dbconnection;

import dto.MembreDto;
import entity.Categorie;
import entity.Membre;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConnexionBd implements IActionDb {
    private Connection connection;
    private final String bdName;

    public ConnexionBd(String bdName) {
        this.bdName = bdName;
    }

    public void open() {
        String url = "jdbc:sqlite:" + bdName;
        try {
            // Établissement de la connexion
            connection = DriverManager.getConnection(url);
            //System.out.println("Connexion à la base de donnée réussie");
        } catch (SQLException e) {
            //connection = null;
            System.out.println("Echec de la connexion à la BD "+ e.getMessage());
        }
    }


    public void closeConnection() {
        try {
            if(connection != null) {
                connection.close();
                //System.out.println("Fermeture de la connexion à la BD");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public int executeInsert(MembreDto membreDto) {
        String sql = "INSERT INTO membre(nom, prenom, categorie, email, phone, domaine, matricule) VALUES (?, ?, ?, ?, ?, ?, ?)";
        int ret = 0;
        open();
        if(connection!=null) {
            try {
                PreparedStatement stmt = connection.prepareStatement(sql);

                stmt.setString(1, membreDto.getNom());
                stmt.setString(2, membreDto.getPrenom());
                stmt.setString(3, membreDto.getCategorie().toString().toUpperCase());
                stmt.setString(4, membreDto.getEmail());
                stmt.setString(5, membreDto.getPhone());
                stmt.setString(6, membreDto.getDomaine().toUpperCase());
                stmt.setString(7, membreDto.getMatricule());

                if(stmt.executeUpdate() == 1) {
                    System.out.println("Personnel enregistrer avec succes");
                    System.out.println(membreDto);
                    ret = 1;
                }
                else
                    System.out.println("impossible d'exécuter la requete");

            } catch (SQLException e) {
                System.out.println("impossible d'exécuter la requete"); //ret = 0
                //throw new RuntimeException(e);
            }
            //return ret;
        }
        else {
            System.out.println("Connexion impossible à la BD");
            ret = 2;
        }
        closeConnection();
        return ret;
    }

    public int executeUpdate(MembreDto membreDto, String id) {
        String sql = "UPDATE membre SET " +
                "nom=?," +
                "prenom=?," +
                "categorie=?," +
                "email=?," +
                "matricule=?," +
                "phone=?," +
                "domaine=?" +
                "WHERE id=?";
        int ret = 0;
        open();
        if(connection!=null) {
            try {
                PreparedStatement stmt = connection.prepareStatement(sql);

                stmt.setString(1, membreDto.getNom());
                stmt.setString(2, membreDto.getPrenom());
                stmt.setString(3, membreDto.getCategorie().toString().toUpperCase());
                stmt.setString(4, membreDto.getEmail());
                stmt.setString(5, membreDto.getMatricule());
                stmt.setString(6, membreDto.getPhone());
                stmt.setString(7, membreDto.getDomaine().toUpperCase());
                stmt.setString(8, id);

                if(stmt.executeUpdate() == 1) {
                    System.out.println("Personnel Modifier avec succes");
                    ret = 1;
                }
                else
                    System.out.println("membre introuvable");

            } catch (SQLException e) {
                System.out.println("impossible d'exécuter la requete"); //ret = 0
                //throw new RuntimeException(e);
            }
            //return ret;
        }
        else {
            System.out.println("Connexion impossible à la BD");
            ret = 2;
        }
        closeConnection();
        return ret;
    }

    public int executeDetele(String id) {
        String sql = "DELETE FROM membre WHERE id=?";
        int ret = 0;
        open();
        if(connection!=null) {
            try {
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setString(1, id);

                if(stmt.executeUpdate() == 1) {
                    System.out.println("Personnel Supprimé avec succes");
                    ret = 1;
                }
                else
                    System.out.println("membre introuvable");

            } catch (SQLException e) {
                System.out.println("impossible d'exécuter la requete"); //ret = 0
                //throw new RuntimeException(e);
            }
            //return ret;
        }
        else {
            System.out.println("Connexion impossible à la BD");
            ret = 2;
        }
        closeConnection();
        return ret;
    }

    public List<Membre> executeFind(String text) {
        String sql = """
        SELECT id, nom, prenom, categorie, email, matricule, phone, domaine, isrouge
        FROM membre
        WHERE LOWER(nom) LIKE ? OR LOWER(prenom) LIKE ? OR LOWER(email) LIKE ? OR LOWER(categorie) LIKE ?
        """;

        List<Membre> membreList = new ArrayList<>();
        open();
        if (connection != null){
            try {
                PreparedStatement stmt = connection.prepareStatement(sql);

                String likeTerm = "%" + text + "%";
                stmt.setString(1, likeTerm);
                stmt.setString(2, likeTerm);
                stmt.setString(3, likeTerm);
                stmt.setString(4, likeTerm);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Membre membre = new Membre();
                        membre.setId(rs.getString("id"));
                        membre.setNom(rs.getString("nom"));
                        membre.setPrenom(rs.getString("prenom"));
                        membre.setCategorie(Categorie.valueOf(rs.getString("categorie").toUpperCase()));
                        membre.setEmail(rs.getString("email"));
                        membre.setMatricule(rs.getString("matricule"));
                        membre.setPhone(rs.getString("phone"));
                        membre.setDomaine(rs.getString("domaine"));
                        membre.setRouge(rs.getBoolean("isrouge"));
                        membreList.add(membre);
                    }
                }
            } catch (SQLException e) {
                System.out.println("erreur d'execution de la requete");
                //throw new RuntimeException(e);
            }
        }
        closeConnection();
        return membreList;
    }

    public List<Membre> executeselectByCategorie(String categorie) {
        String sql = """
        SELECT id, nom, prenom, categorie, email, matricule, phone, domaine, isrouge
        FROM membre
        WHERE LOWER(categorie) = ?
        """;

        List<Membre> membreList = new ArrayList<>();
        open();
        if (connection != null){
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, categorie.toLowerCase());

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Membre p = new Membre();
                        p.setId(rs.getString("id"));
                        p.setNom(rs.getString("nom"));
                        p.setPrenom(rs.getString("prenom"));
                        p.setCategorie(Categorie.valueOf(rs.getString("categorie").toUpperCase()));
                        p.setEmail(rs.getString("email"));
                        p.setMatricule(rs.getString("matricule"));
                        p.setPhone(rs.getString("phone"));
                        p.setDomaine(rs.getString("domaine"));
                        p.setRouge(rs.getBoolean("isrouge"));
                        membreList.add(p);
                    }
                }
            } catch (SQLException e) {
                System.out.println("erreur d'execution de la requete: " + e.getMessage());
            }
        }
        closeConnection();
        return membreList;
    }


    @Override
    public List<Membre> executeselectByDomaine(String domaine) {
        String cat = "PROFESSEUR";
        String sql = """
        SELECT id, nom, prenom, categorie, email, matricule, phone, domaine, isrouge
        FROM membre
        WHERE LOWER(domaine) LIKE ? AND LOWER(categorie) = ?
        """;

        List<Membre> list = new ArrayList<>();
        open();
        if (connection != null) {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, "%" + domaine.toLowerCase() + "%");
                stmt.setString(2, cat.toLowerCase());
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Membre p = new Membre();
                        p.setId(rs.getString("id"));
                        p.setNom(rs.getString("nom"));
                        p.setPrenom(rs.getString("prenom"));
                        p.setCategorie(Categorie.valueOf(rs.getString("categorie").toUpperCase()));
                        p.setEmail(rs.getString("email"));
                        p.setMatricule(rs.getString("matricule"));
                        p.setPhone(rs.getString("phone"));
                        p.setDomaine(rs.getString("domaine"));
                        p.setRouge(rs.getBoolean("isrouge"));
                        list.add(p);
                    }
                }
            } catch (SQLException e) {
                System.out.println("erreur d'execution de la requete: " + e.getMessage());
            }
        }
        closeConnection();
        return list;
    }

    @Override
    public int executeAddToRedList(String id) {
        String sql = "UPDATE membre SET isrouge = 1 WHERE id = ?";
        int ret = 0;
        open();
        if (connection != null) {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, id);
                ret = (stmt.executeUpdate() == 1) ? 1 : 0;
            } catch (SQLException e) {
                System.out.println("Erreur addToRedList: " + e.getMessage());
            }
        } else ret = 2;
        closeConnection();
        return ret;
    }

    @Override
    public List<Membre> executeselectRedList() {
        String sql = """
        SELECT id, nom, prenom, categorie, email, matricule, phone, domaine, isrouge
        FROM membre
        WHERE isrouge = ?
        """;

        List<Membre> membreList = new ArrayList<>();
        open();
        if (connection != null){
            try {
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setBoolean(1, true);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Membre membre = new Membre();
                        membre.setId(rs.getString("id"));
                        membre.setNom(rs.getString("nom"));
                        membre.setPrenom(rs.getString("prenom"));
                        membre.setCategorie(Categorie.valueOf(rs.getString("categorie").toUpperCase()));
                        membre.setEmail(rs.getString("email"));
                        membre.setMatricule(rs.getString("matricule"));
                        membre.setPhone(rs.getString("phone"));
                        membre.setDomaine(rs.getString("domaine"));
                        membre.setRouge(rs.getBoolean("isrouge"));
                        membreList.add(membre);
                    }
                }
            } catch (SQLException e) {
                System.out.println("erreur d'execution de la requete");
                //throw new RuntimeException(e);
            }
        }
        closeConnection();
        return membreList;
    }

    @Override
    public int executeRemoveToRedList(String id) {
        String sql = "UPDATE membre SET isrouge = 0 WHERE id = ?";
        int ret = 0;
        open();
        if (connection != null) {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, id);
                ret = (stmt.executeUpdate() == 1) ? 1 : 0;
            } catch (SQLException e) {
                System.out.println("Erreur removeToRedList: " + e.getMessage());
            }
        } else ret = 2;
        closeConnection();
        return ret;
    }

    @Override
    public boolean executeInRedList(String id) {
        String sql = "SELECT isrouge FROM membre WHERE id = ?";
        boolean result = false;
        open();
        if (connection != null) {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) result = rs.getBoolean("isrouge");
                }
            } catch (SQLException e) {
                System.out.println("Erreur inRedList: " + e.getMessage());
            }
        }
        closeConnection();
        return result;
    }

    @Override
    public boolean authenticateAdmin(String password) {
        String sql = "SELECT password FROM admin_password";
        boolean result = false;
        open();
        if (connection != null) {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) result = rs.getString("password").equals(password);
                }
            } catch (SQLException e) {
                System.out.println("Erreur inRedList: " + e.getMessage());
            }
        }
        closeConnection();
        return result;
    }

    @Override
    public boolean updatePasswordAdmin(String newPassword) {
        String sql = "UPDATE admin_password SET password = ?";
        boolean result = false;
        open();
        if (connection != null) {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, newPassword);
                result = stmt.executeUpdate() == 1;
            } catch (SQLException e) {
                System.out.println("Erreur removeToRedList: " + e.getMessage());
            }
        }
        closeConnection();
        return result;
    }


}
