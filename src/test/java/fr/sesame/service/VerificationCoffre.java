package fr.sesame.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import fr.sesame.model.Entree;
import fr.sesame.persistance.CheminsCoffre;

/**
 * Vérification manuelle de la classe {@link Coffre}, à lancer depuis l'IDE.
 *
 * Ce n'est pas un test JUnit : Maven ne l'exécute pas avec {@code mvnw test}.
 * Chaque ligne affichée indique en commentaire la valeur attendue.
 * Les tests automatiques sont dans {@link CoffreTest}.
 */
public class VerificationCoffre {
    /**
     * Crée un coffre dans un dossier temporaire, puis teste l'ouverture,
     * l'ajout, la modification, la réouverture et la suppression.
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {

        try {

            // on travaille dans un dossier temporaire pour ne pas toucher au vrai coffre
            Path dossier = Files.createTempDirectory("sesame-test");
            System.setProperty("user.home", dossier.toString());

            Coffre.creer("test");
            System.out.println("existe apres creation : " + CheminsCoffre.existe());      // attendu : true

            try {
                Coffre.ouvrir("faux");
                System.out.println("mauvais mot de passe : ACCEPTE (probleme)");
            } catch (Exception e) {
                System.out.println("mauvais mot de passe : refuse");                    // attendu
            }

            Coffre c = Coffre.ouvrir("test");
            System.out.println("coffre neuf vide : " + c.lister().isEmpty());            // attendu : true

            Entree e = c.ajouter(new Entree("github.com", "pierre", "secret", "Web", LocalDate.of(2027, 1, 1)));
            System.out.println("id attribue : " + e.getId());                            // attendu : 1

            Entree relue = c.lister().get(0);
            System.out.println("relue : " + relue.getSite() + " / " + relue.getMotDePasse());   // attendu : github.com / secret

            c.modifier(new Entree(e.getId(), "gitlab.com", "pierre", "nouveau", "Web", null));
            System.out.println("apres modif : " + c.lister().get(0).getSite());          // attendu : gitlab.com

            c.close();
            c = Coffre.ouvrir("test");
            System.out.println("apres reouverture : " + c.lister().size() + " entree");  // attendu : 1

            c.supprimer(e.getId());
            System.out.println("apres suppression : " + c.lister().size() + " entree");  // attendu : 0

            c.close();

        } catch (Exception e) {
            System.err.println(e);
        }

    }
}