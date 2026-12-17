package fr.sesame.persistance;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Structure des tables du coffre.
 *
 * @author Pierre PUGET
 */
public class Schema {

    /** Table d'identité du coffre : une seule ligne avec le sel, les itérations et le témoin chiffré. */
    private static final String SQL_INFOS_COFFRE = """
            CREATE TABLE IF NOT EXISTS infos_coffre (
                id          INTEGER PRIMARY KEY CHECK (id = 1),
                nom         TEXT    NOT NULL,
                sel         BLOB    NOT NULL,
                iterations  INTEGER NOT NULL,
                temoin      TEXT    NOT NULL,
                cree_le     TEXT    NOT NULL
            )
            """;

    /** Table des entrées, avec le mot de passe chiffré. */
    private static final String SQL_ENTREE = """
            CREATE TABLE IF NOT EXISTS entree (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                site         TEXT NOT NULL,
                identifiant  TEXT NOT NULL DEFAULT '',
                mdp_chiffre  TEXT NOT NULL,
                categorie    TEXT NOT NULL DEFAULT '',
                date_expiration TEXT
            )
            """;

    /** Index sur le site, pour retrouver une entrée sans parcourir toute la table. */
    private static final String SQL_INDEX_SITE =
            "CREATE INDEX IF NOT EXISTS idx_entree_site ON entree(site)";           // un index permet de retrouver une valeur sans parcourir toute la table, utile pour les colonnes sur lesquelles on filtre souvent

    /** Index sur la catégorie, pour le filtrage par la barre latérale. */
    private static final String SQL_INDEX_CATEGORIE =
            "CREATE INDEX IF NOT EXISTS idx_entree_categorie ON entree(categorie)";

    /**
     * Classe utilitaire : pas d'instance.
     */
    private Schema() {
    }

    /**
     * Crée les tables et les index du coffre s'ils n'existent pas encore.
     *
     * @param conn la connexion au fichier du coffre
     * @throws SQLException si une instruction SQL échoue
     */
    public static void creerTables(Connection conn) throws SQLException {     // la définition des tables
        Statement stmt = conn.createStatement();
        // crée les tables à l'aide des constantes SQL déclarées en haut
        // je les ai séparées de la méthode par souci de propreté et de lisibilité
        stmt.execute(SQL_INFOS_COFFRE);
        stmt.execute(SQL_ENTREE);
        stmt.execute(SQL_INDEX_SITE);
        stmt.execute(SQL_INDEX_CATEGORIE);
    }

}
