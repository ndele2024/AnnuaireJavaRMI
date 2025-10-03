package dbconnection;

import dto.PersonnelDto;
import entity.Categorie;
import entity.Personnel;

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
            System.out.println("Connexion à la base de donnée réussie");
        } catch (SQLException e) {
            //connection = null;
            System.out.println("Echec de la connexion à la BD "+ e.getMessage());
        }
    }

    //public Connection getConnection () {
    //    return connection;
    //}

    public void closeConnection() {
        try {
            if(connection != null) {
                connection.close();
                System.out.println("Fermeture de la connexion à la BD");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public int executeInsert(PersonnelDto personnelDto) {
        String sql = "INSERT INTO personnel(nom, prenom, categorie, email, phone, domaine) VALUES (?, ?, ?, ?, ?, ?)";
        int ret = 0;
        open();
        if(connection!=null) {
            try {
                PreparedStatement stmt = connection.prepareStatement(sql);

                stmt.setString(1, personnelDto.getNom());
                stmt.setString(2, personnelDto.getPrenom());
                stmt.setString(3, personnelDto.getCategorie().toString());
                stmt.setString(4, personnelDto.getEmail());
                stmt.setString(5, personnelDto.getPhone());
                stmt.setString(6, personnelDto.getDomaine());

                if(stmt.executeUpdate() == 1) {
                    System.out.println("Personnel enregistrer avec succes");
                    System.out.println(personnelDto);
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

    public int executeUpdate(PersonnelDto personnelDto, String matricule) {
        String sql = "UPDATE personnel SET " +
                "nom=?," +
                "prenom=?," +
                "categorie=?," +
                "email=?," +
                "phone=?," +
                "domaine=?" +
                "WHERE matricule=?";
        int ret = 0;
        open();
        if(connection!=null) {
            try {
                PreparedStatement stmt = connection.prepareStatement(sql);

                stmt.setString(1, personnelDto.getNom());
                stmt.setString(2, personnelDto.getPrenom());
                stmt.setString(3, personnelDto.getCategorie().toString());
                stmt.setString(4, personnelDto.getEmail());
                stmt.setString(5, personnelDto.getPhone());
                stmt.setString(6, personnelDto.getDomaine());
                stmt.setString(7, matricule);

                if(stmt.executeUpdate() == 1) {
                    System.out.println("Personnel Modifier avec succes");
                    ret = 1;
                }
                else
                    System.out.println("personnel introuvable");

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

    public int executeDetele(String matricule) {
        String sql = "DELETE FROM personnel WHERE matricule=?";
        int ret = 0;
        open();
        if(connection!=null) {
            try {
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setString(1, matricule);

                if(stmt.executeUpdate() == 1) {
                    System.out.println("Personnel Supprimé avec succes");
                    ret = 1;
                }
                else
                    System.out.println("personnel introuvable");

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

    public List<Personnel> executeFind(String text) {
        String sql = """
        SELECT matricule, nom, prenom, categorie, email, phone, domaine
        FROM personnel
        WHERE LOWER(nom) LIKE ? OR LOWER(prenom) LIKE ? OR LOWER(email) LIKE ? OR LOWER(categorie) LIKE ?
        """;

        List<Personnel> personnelList = new ArrayList<>();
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
                        Personnel personnel = new Personnel();
                        personnel.setMatricule(rs.getString("matricule"));
                        personnel.setNom(rs.getString("nom"));
                        personnel.setPrenom(rs.getString("prenom"));
                        personnel.setCategorie(Categorie.valueOf(rs.getString("categorie").toUpperCase()));
                        personnel.setEmail(rs.getString("email"));
                        personnel.setPhone(rs.getString("phone"));
                        personnel.setDomaine(rs.getString("domaine"));
                        personnelList.add(personnel);
                    }
                }
            } catch (SQLException e) {
                System.out.println("erreur d'execution de la requete");
                //throw new RuntimeException(e);
            }
        }
        closeConnection();
        return personnelList;
    }

//    public List<Personnel> executeselectByCategorie(String text) {
//        String sql = """
//        SELECT matricule, nom, prenom, categorie, email, phone, domaine
//        FROM personnel
//        WHERE nom LIKE ? OR prenom LIKE ? OR email LIKE ? OR categorie LIKE ?
//        """;
//
//        List<Personnel> personnelList = new ArrayList<>();
//
//        try {
//            PreparedStatement stmt = connection.prepareStatement(sql);
//
//            String likeTerm = "%" + text + "%";
//            stmt.setString(1, likeTerm);
//            stmt.setString(2, likeTerm);
//            stmt.setString(3, likeTerm);
//            stmt.setString(4, likeTerm);
//
//            try (ResultSet rs = stmt.executeQuery()) {
//                while (rs.next()) {
//                    Personnel personnel = new Personnel();
//                    personnel.setMatricule(rs.getString("matricule"));
//                    personnel.setNom(rs.getString("nom"));
//                    personnel.setPrenom(rs.getString("prenom"));
//                    personnel.setCategorie(Categorie.valueOf(rs.getString("categorie")));
//                    personnel.setEmail(rs.getString("email"));
//                    personnel.setPhone(rs.getString("phone"));
//                    personnel.setDomaine(rs.getString("domaine"));
//                    personnel.setRouge(rs.getBoolean("isrouge"));
//                    personnelList.add(personnel);
//                }
//            }
//        } catch (SQLException e) {
//            System.out.println("erreur d'execution de la requete");
//            //throw new RuntimeException(e);
//        }
//        return personnelList;
//    }

    public List<Personnel> executeselectByCategorie(String categorie) {
        String sql = """
        SELECT matricule, nom, prenom, categorie, email, phone, domaine, isrouge
        FROM personnel
        WHERE LOWER(categorie) = ?
        """;

        List<Personnel> personnelList = new ArrayList<>();
        open();
        if (connection != null){
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, categorie.toLowerCase());

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Personnel p = new Personnel();
                        p.setMatricule(rs.getString("matricule"));
                        p.setNom(rs.getString("nom"));
                        p.setPrenom(rs.getString("prenom"));
                        p.setCategorie(Categorie.valueOf(rs.getString("categorie").toUpperCase()));
                        p.setEmail(rs.getString("email"));
                        p.setPhone(rs.getString("phone"));
                        p.setDomaine(rs.getString("domaine"));
                        p.setRouge(rs.getBoolean("isrouge"));
                        personnelList.add(p);
                    }
                }
            } catch (SQLException e) {
                System.out.println("erreur d'execution de la requete: " + e.getMessage());
            }
        }
        closeConnection();
        return personnelList;
    }


//    @Override
//    public List<Personnel> executeselectByDomaine(String text) {
//        return null;
//    }

    @Override
    public List<Personnel> executeselectByDomaine(String domaine) {
        String sql = """
        SELECT matricule, nom, prenom, categorie, email, phone, domaine, isrouge
        FROM personnel
        WHERE LOWER(domaine) LIKE ?
        """;

        List<Personnel> list = new ArrayList<>();
        open();
        if (connection != null) {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, "%" + domaine.toLowerCase() + "%");
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Personnel p = new Personnel();
                        p.setMatricule(rs.getString("matricule"));
                        p.setNom(rs.getString("nom"));
                        p.setPrenom(rs.getString("prenom"));
                        p.setCategorie(Categorie.valueOf(rs.getString("categorie").toUpperCase()));
                        p.setEmail(rs.getString("email"));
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

//    @Override
//    public int executeAddToRedList(String matricule) {
//        return 0;
//    }
//
//    @Override
//    public int executeRemoveToRedList(String matricule) {
//        return 0;
//    }
//
//    @Override
//    public boolean executeInRedList(String matricule) {
//        return false;
//    }

    @Override
    public int executeAddToRedList(String matricule) {
        String sql = "UPDATE personnel SET isrouge = 1 WHERE matricule = ?";
        int ret = 0;
        open();
        if (connection != null) {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, matricule);
                ret = (stmt.executeUpdate() == 1) ? 1 : 0;
            } catch (SQLException e) {
                System.out.println("Erreur addToRedList: " + e.getMessage());
            }
        } else ret = 2;
        closeConnection();
        return ret;
    }

    @Override
    public int executeRemoveToRedList(String matricule) {
        String sql = "UPDATE personnel SET isrouge = 0 WHERE matricule = ?";
        int ret = 0;
        open();
        if (connection != null) {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, matricule);
                ret = (stmt.executeUpdate() == 1) ? 1 : 0;
            } catch (SQLException e) {
                System.out.println("Erreur removeToRedList: " + e.getMessage());
            }
        } else ret = 2;
        closeConnection();
        return ret;
    }

    @Override
    public boolean executeInRedList(String matricule) {
        String sql = "SELECT isrouge FROM personnel WHERE matricule = ?";
        boolean result = false;
        open();
        if (connection != null) {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, matricule);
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


}
