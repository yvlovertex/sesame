package fr.sesame;

import fr.sesame.ihm.EcranConnexion;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe principale JavaFX de l'application Sésame.
 * Elle crée l'écran de connexion, applique la feuille de style
 * et affiche la fenêtre.
 *
 * @author Julyan KLEIN
 */
public class App extends Application {

    /**
     * Constructeur appelé par JavaFX au lancement de l'application.
     */
    public App() {
    }

    /**
     * Construit et affiche la fenêtre principale.
     *
     * @param fenetre la fenêtre fournie par JavaFX
     */
    @Override
    public void start(Stage fenetre) {
        EcranConnexion ecranConnexion = new EcranConnexion();

        Scene scene = new Scene(ecranConnexion, 1200, 760);
        scene.getStylesheets().add(getClass().getResource("css/style.css").toExternalForm());

        fenetre.setTitle("Sésame");
        fenetre.setMinWidth(900);
        fenetre.setMinHeight(600);
        fenetre.setScene(scene);
        fenetre.show();

        ecranConnexion.donnerLeFocus();
    }

    /**
     * Lance l'application.
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
