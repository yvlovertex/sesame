package fr.sesame.persistance;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/**
 * Emplacement du fichier du coffre sur le disque.
 *
 * @author Pierre PUGET
 */
public class CheminsCoffre {

    /** Dossier des coffres, dans le répertoire personnel de l'utilisateur. */
    private static final String DOSSIER = ".sesame";

    /** Nom du coffre, repris dans le nom du fichier et dans la table infos_coffre. */
    public static final String NOM_COFFRE = "coffre";

    /** Caractères autorisés dans un nom de coffre : ni séparateur de chemin, ni accent. */
    private static final Pattern NOM_VALIDE = Pattern.compile("[A-Za-z0-9_-]{1,50}");

    /**
     * Classe utilitaire : pas d'instance.
     */
    private CheminsCoffre() {
    }

    /**
     * Renvoie le chemin du fichier du coffre, en créant le dossier si besoin.
     *
     * @return le chemin de coffre.db dans le dossier .sesame
     * @throws IOException si le dossier ne peut pas être créé
     */
    public static Path cheminCoffre() throws IOException { // c'est le seul endroit où le programme sait où vit le
                                                          // fichier
        verifierNom(); // le nom est une constante, donc ce test ne peut échouer que si on la modifie
        Path dossier = Path.of(System.getProperty("user.home"), DOSSIER);
        Files.createDirectories(dossier);
        return dossier.resolve(NOM_COFFRE + ".db"); // construit le nom du fichier : coffre.db
    }

    /**
     * Vérifie que le nom du coffre est utilisable comme nom de fichier.
     *
     * @throws IllegalArgumentException si le nom contient un caractère interdit
     */
    private static void verifierNom() { // vérifie que le nom ne contient que des caractères autorisés, pour qu'il ne
                                        // puisse pas faire sortir le fichier du dossier .sesame
        if (NOM_COFFRE == null || !NOM_VALIDE.matcher(NOM_COFFRE).matches()) {
            throw new IllegalArgumentException("Nom de coffre invalide : " + NOM_COFFRE);
        }
    }

    /**
     * Indique si le coffre existe déjà sur le disque.
     *
     * @return true si le fichier du coffre est présent
     * @throws IOException si le dossier des coffres n'est pas accessible
     */
    public static boolean existe() throws IOException {
        Path fichier = cheminCoffre();
        // un fichier vide est un coffre jamais initialisé, il ne compte pas
        return Files.exists(fichier) && Files.size(fichier) > 0;    // j'avais un bug sur lequel je suis resté longetemps parce qu'un coffre existais deja mais n'avais rien dedans donc bug
    }

}
