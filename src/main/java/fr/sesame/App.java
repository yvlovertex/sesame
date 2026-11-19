package fr.sesame;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe principale JavaFX de l'application Sésame.
 * Elle charge la vue FXML de départ, applique la feuille de style
 * et affiche la fenêtre.
 *
 * @author Julyan KLEIN
 */
public class App extends Application {

    /**
     * Construit et affiche la fenêtre principale.
     *
     * @param fenetre la fenêtre fournie par JavaFX
     * @throws IOException si le fichier FXML est introuvable
     */
    @Override
    public void start(Stage fenetre) throws IOException {
        Parent racine = FXMLLoader.load(getClass().getResource("view/accueil.fxml"));

        Scene scene = new Scene(racine, 1200, 760);
        scene.getStylesheets().add(getClass().getResource("css/style.css").toExternalForm());

        fenetre.setTitle("Sésame");
        fenetre.setMinWidth(900);
        fenetre.setMinHeight(600);
        fenetre.setScene(scene);
        fenetre.show();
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
