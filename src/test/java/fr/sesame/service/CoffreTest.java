package fr.sesame.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import fr.sesame.model.Entree;
import fr.sesame.persistance.CheminsCoffre;

/**
 * Tests de la classe {@link Coffre}, sur un vrai fichier SQLite placé dans un dossier temporaire.
 */
class CoffreTest {

    /** Mot de passe maître utilisé pour tous les tests. */
    private static final String MDP = "maitre";

    /** Dossier temporaire créé et supprimé par JUnit pour chaque test. */
    @TempDir
    Path dossierTemporaire;

    /** Vrai dossier personnel, remis en place après chaque test. */
    private String vraiDossierPersonnel;

    /** Coffre ouvert avant chaque test. */
    private Coffre coffre;

    /**
     * Redirige le coffre vers le dossier temporaire, pour ne jamais toucher au vrai coffre,
     * puis crée et ouvre un coffre vide.
     *
     * @throws Exception si la création ou l'ouverture échoue
     */
    @BeforeEach
    void creerUnCoffreVide() throws Exception {
        vraiDossierPersonnel = System.getProperty("user.home");
        System.setProperty("user.home", dossierTemporaire.toString());   // cheminCoffre() relit user.home à chaque appel
        Coffre.creer(MDP);
        coffre = Coffre.ouvrir(MDP);
    }

    /**
     * Ferme le coffre et remet le vrai dossier personnel.
     *
     * @throws Exception si la fermeture échoue
     */
    @AfterEach
    void fermerLeCoffre() throws Exception {
        coffre.close();
        System.setProperty("user.home", vraiDossierPersonnel);
    }

    /**
     * Crée une entrée de test, pas encore enregistrée.
     *
     * @return l'entrée
     */
    private Entree nouvelleEntree() {
        return new Entree("github.com", "pierre", "secret", "Web", LocalDate.of(2027, 1, 1));
    }

    /**
     * Après la création, le fichier du coffre existe.
     *
     * @throws Exception si le dossier n'est pas accessible
     */
    @Test
    void creerFabriqueLeFichier() throws Exception {
        assertTrue(CheminsCoffre.existe());
    }

    /**
     * Un coffre neuf ne contient aucune entrée.
     *
     * @throws Exception si la lecture échoue
     */
    @Test
    void unCoffreNeufEstVide() throws Exception {
        assertTrue(coffre.lister().isEmpty());
    }

    /**
     * Un mauvais mot de passe maître est refusé.
     */
    @Test
    void mauvaisMotDePasseRefuse() {
        assertThrows(Exception.class, () -> Coffre.ouvrir("faux"));
    }

    /**
     * Une entrée ajoutée reçoit un identifiant et se relit à l'identique, mot de passe déchiffré.
     *
     * @throws Exception si l'écriture ou la lecture échoue
     */
    @Test
    void ajouterPuisRelire() throws Exception {
        Entree ajoutee = coffre.ajouter(nouvelleEntree());
        assertTrue(ajoutee.estEnregistree());

        List<Entree> entrees = coffre.lister();
        assertEquals(1, entrees.size());
        Entree relue = entrees.get(0);
        assertEquals("github.com", relue.getSite());
        assertEquals("pierre", relue.getIdentifiant());
        assertEquals("secret", relue.getMotDePasse());
        assertEquals(LocalDate.of(2027, 1, 1), relue.getDateExpiration());
    }

    /**
     * Les entrées sont toujours là après avoir fermé puis rouvert le coffre.
     *
     * @throws Exception si l'écriture ou la lecture échoue
     */
    @Test
    void lesDonneesSurviventALaFermeture() throws Exception {
        coffre.ajouter(nouvelleEntree());
        coffre.close();
        coffre = Coffre.ouvrir(MDP);
        assertEquals(1, coffre.lister().size());
    }

    /**
     * Une modification est bien enregistrée.
     *
     * @throws Exception si l'écriture ou la lecture échoue
     */
    @Test
    void modifierEnregistreLesChangements() throws Exception {
        Entree ajoutee = coffre.ajouter(nouvelleEntree());
        Entree modifiee = new Entree(ajoutee.getId(), "gitlab.com", "pierre", "nouveau", "Web", null);
        coffre.modifier(modifiee);

        Entree relue = coffre.lister().get(0);
        assertEquals("gitlab.com", relue.getSite());
        assertEquals("nouveau", relue.getMotDePasse());
        assertEquals(null, relue.getDateExpiration());
    }

    /**
     * Une entrée supprimée disparaît du coffre.
     *
     * @throws Exception si l'écriture ou la lecture échoue
     */
    @Test
    void supprimerRetireLEntree() throws Exception {
        Entree ajoutee = coffre.ajouter(nouvelleEntree());
        coffre.supprimer(ajoutee.getId());
        assertTrue(coffre.lister().isEmpty());
    }
}
