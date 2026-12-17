package fr.sesame.persistance;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Ouverture de la connexion JDBC vers le fichier SQLite du coffre.
 *
 * @author Pierre PUGET
 */
public class ConnexionCoffre {

    /**
     * Classe utilitaire : pas d'instance.
     */
    private ConnexionCoffre() {
    }

    /**
     * Ouvre une connexion vers le fichier du coffre.
     *
     * @return une connexion SQLite ouverte
     * @throws SQLException si la base refuse la connexion
     * @throws IOException  si le chemin du coffre n'est pas accessible
     */
    public static Connection conx() throws SQLException, IOException {  // seul endroit qui sait comment on parle à SQLite, avec le préfixe jdbc:sqlite: . Les autres méthodes demandent juste une connexion
        String url = "jdbc:sqlite:" + CheminsCoffre.cheminCoffre();
        return DriverManager.getConnection(url);
    }
}
