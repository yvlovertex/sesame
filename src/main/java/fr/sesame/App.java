package fr.sesame;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

/**
 * Classe principale JavaFX de l'application Sésame.
 * Elle construit l'interface en Java, applique la feuille de style
 * et affiche la fenêtre.
 *
 * @author Julyan KLEIN
 */
public class App extends Application {

    /**
     * Construit et affiche la fenêtre principale.
     *
     * @param fenetre la fenêtre fournie par JavaFX
     */
    @Override
    public void start(Stage fenetre) {
        //icone
        SVGPath dessinCadenas = new SVGPath();
dessinCadenas.setContent("M7 10V7a5 5 0 0 1 10 0v3h1a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2h1zm2 0h6V7a3 3 0 0 0-6 0v3z");
        dessinCadenas.getStyleClass().add("icone-dessin");

        StackPane iconbackground = new StackPane();
        iconbackground.getChildren().add(dessinCadenas);
        iconbackground.setPrefSize(44, 44);
        iconbackground.setMaxSize(44, 44);
        iconbackground.getStyleClass().add("icone-fond");

        Label titre = new Label("Déverrouiller le coffre");
        titre.getStyleClass().add("titre");

        VBox colonne = new VBox();

        Label FileName = new Label("coffre.vault");
        FileName.getStyleClass().add("texte-secondaire");

        Label libelléLabel = new Label("mdp maître");
        libelléLabel.getStyleClass().add("libelle");

        PasswordField mdpChamp = new PasswordField();
        mdpChamp.setPrefHeight(40);
        mdpChamp.setMaxWidth(Double.MAX_VALUE);
        mdpChamp.getStyleClass().add("champ");

        Label messageErreur = new Label();
        messageErreur.getStyleClass().add("message-erreur");
        messageErreur.setVisible(false);
        messageErreur.setManaged(false);

        Button logBtn = new Button("Déverouiller");
        logBtn.setDefaultButton(true);
        logBtn.setMaxWidth(Double.MAX_VALUE);
        logBtn.setPrefHeight(40);
        logBtn.getStyleClass().add("bouton-principal");

        Hyperlink leftLink = new Hyperlink("ouvrir un autre fichier");
        leftLink.getStyleClass().add("lien");

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        Hyperlink rightLink = new Hyperlink("créer un coffre");
        rightLink.getStyleClass().add("lien");


        HBox ligneLiens = new HBox();
        ligneLiens.getChildren().addAll(leftLink, espace, rightLink);

        Label mentionSecurite = new Label("Chiffrement AES-256-GCM, clé dérivée par PBKDF2");
        mentionSecurite.getStyleClass().add("mention");
        BorderPane.setAlignment(mentionSecurite, Pos.CENTER);
        BorderPane.setMargin(mentionSecurite, new Insets(20));

        // 2. Rangement : plusieurs composants -> une VBox (colonne)
        colonne.getChildren().addAll(iconbackground, titre, FileName, libelléLabel, mdpChamp, messageErreur, logBtn, ligneLiens);
        colonne.setSpacing(8);
        colonne.setMaxWidth(340);
        colonne.setMaxHeight(Region.USE_PREF_SIZE);
        colonne.setAlignment(Pos.CENTER_LEFT);

        // 3. La VBox va au centre du BorderPane (la racine)
        BorderPane racine = new BorderPane();
        racine.setCenter(colonne);
        racine.setBottom(mentionSecurite);

        // 4. Scène + feuille de style
        Scene scene = new Scene(racine, 1200, 760);
        scene.getStylesheets().add(getClass().getResource("css/style.css").toExternalForm());

        // 5. Fenêtre
        fenetre.setTitle("Sésame");
        fenetre.setMinWidth(900);
        fenetre.setMinHeight(600);
        fenetre.setScene(scene);
        fenetre.show();

        mdpChamp.requestFocus();

        VBox.setMargin(iconbackground, new Insets(0, 0, 10, 0));
        VBox.setMargin(libelléLabel, new Insets(12, 0, 0, 0));
        VBox.setMargin(logBtn, new Insets(8, 0, 0, 0));
        VBox.setMargin(ligneLiens, new Insets(4, 0, 0, 0));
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
