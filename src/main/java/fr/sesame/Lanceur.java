package fr.sesame;

/**
 * Point d'entrée du fichier JAR.
 * Java refuse de lancer directement depuis un JAR une classe qui hérite
 * de {@code Application} : cette classe intermédiaire appelle donc
 * simplement {@link App#main(String[])}.
 *
 * @author Julyan KLEIN
 */
public class Lanceur {

    /**
     * Classe de démarrage uniquement : pas d'instance.
     */
    private Lanceur() {
    }

    /**
     * Démarre l'application Sésame.
     *
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        App.main(args);
    }
}
