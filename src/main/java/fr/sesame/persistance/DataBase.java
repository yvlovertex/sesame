package fr.sesame.model;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;
import java.sql.ResultSet;
import fr.sesame.model.Entree;

import java.nio.file.Path;

public class DataBase {

    // ===== Privées =====
    private static final String DOSSIER = ".sesame";
    private static final String EXTENSION = ".db";

    private static final Pattern NOM_VALIDE = Pattern.compile("[A-Za-z0-9_-]{1,50}");

    private static final String SQL_INFOS_COFFRE = """
            CREATE TABLE IF NOT EXISTS infos_coffre (
                id          INTEGER PRIMARY KEY CHECK (id = 1),
                nom         TEXT    NOT NULL,
                sel         BLOB    NOT NULL,
                iterations  INTEGER NOT NULL,
                canari      TEXT    NOT NULL,
                cree_le     TEXT    NOT NULL
            )
            """;

    private static final String SQL_ENTREE = """
            CREATE TABLE IF NOT EXISTS entree (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                site         TEXT NOT NULL,
                identifiant  TEXT NOT NULL DEFAULT '',
                mdp_chiffre  TEXT NOT NULL,
                categorie    TEXT NOT NULL DEFAULT ''
            )
            """;

    private static final String SQL_INDEX_SITE =
            "CREATE INDEX IF NOT EXISTS idx_entree_site ON entree(site)";           //creation d'index pour une compilation plus rapide pour trouver une valeur sans parcourire toute la table utile pour des valeur qu'on cherche souvent 

    private static final String SQL_INDEX_CATEGORIE =
            "CREATE INDEX IF NOT EXISTS idx_entree_categorie ON entree(categorie)";



    private static Path cheminCoffre(String nom) throws IOException {
        verifierNom(nom);
        Path dossier = Path.of(System.getProperty("user.home"), DOSSIER);
        Files.createDirectories(dossier);
        return dossier.resolve(nom + EXTENSION);
    }

    private static String url(String nom) throws IOException {
        return "jdbc:sqlite:" + cheminCoffre(nom);
    }
    private static Connection conx(String url) {
        return DriverManager.getConnection(url); 
    }

    private static void verifierNom(String nom) {
        if (nom == null || !NOM_VALIDE.matcher(nom).matches()) {
            throw new IllegalArgumentException("Nom de coffre invalide : " + nom);
        }
    }

   private static void creerTables(Connection conn) throws SQLException {

        var stmt = conn.createStatement();
        // creer les tables a l'aide des variables
        stmt.execute(SQL_INFOS_COFFRE);
        stmt.execute(SQL_ENTREE);
        stmt.execute(SQL_INDEX_SITE);
        stmt.execute(SQL_INDEX_CATEGORIE);
        stmt.execute("PRAGMA user_version = 1");

    }
    private Entree lireEntree(ResultSet rs) throws SQLException {
        return new Entree(
                rs.getInt("id"),
                rs.getString("site"),
                rs.getString("identifiant"),
                rs.getString("mdp_chiffre"),
                rs.getString("categorie"));
    }
}