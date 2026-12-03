package fr.sesame.ihm;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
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

/**
 * Écran de connexion : demande le mot de passe maître pour déverrouiller le coffre.
 * Cette classe hérite de {@link BorderPane} : l'écran EST un BorderPane, avec
 * le formulaire au centre et la mention de sécurité en bas.
 *
 * @author Julyan KLEIN
 */
public class EcranConnexion extends BorderPane {

    /** Champ de saisie du mot de passe maître. */
    private PasswordField champMotDePasse;

    /** Message affiché sous le champ quand le mot de passe est faux (caché au départ). */
    private Label messageErreur;

    /** Bouton qui lance la vérification du mot de passe. */
    private Button boutonDeverrouiller;

    private static final int ESSAIS_MAX = 3;

    private static final String MDP_TEMP = "test";

    private int essaisRestants;

    /**
     * Construit l'écran de connexion et range tous ses composants.
     */
    public EcranConnexion() {
        // Icône : un cadenas blanc dans un carré noir arrondi //
        SVGPath dessinCadenas = new SVGPath();
        dessinCadenas.setContent("M7 10V7a5 5 0 0 1 10 0v3h1a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2h1zm2 0h6V7a3 3 0 0 0-6 0v3z");
        dessinCadenas.getStyleClass().add("icone-dessin");

        StackPane fondIcone = new StackPane();
        fondIcone.getChildren().add(dessinCadenas);
        fondIcone.setPrefSize(44, 44);
        fondIcone.setMaxSize(44, 44);
        fondIcone.getStyleClass().add("icone-fond");

        // Textes
        Label titre = new Label("Déverrouiller le coffre");
        titre.getStyleClass().add("titre");

        Label nomFichier = new Label("coffre.vault");
        nomFichier.getStyleClass().add("texte-secondaire");

        Label libelleMotDePasse = new Label("Mot de passe maître");
        libelleMotDePasse.getStyleClass().add("libelle");

        // Attributs : pas de type devant, sinon on créerait une variable locale
        champMotDePasse = new PasswordField();
        champMotDePasse.setPrefHeight(40);
        champMotDePasse.setMaxWidth(Double.MAX_VALUE);
        champMotDePasse.getStyleClass().add("champ");

        messageErreur = new Label();
        messageErreur.getStyleClass().add("message-erreur");
        messageErreur.setVisible(false);
        messageErreur.setManaged(false);

        boutonDeverrouiller = new Button("Déverrouiller");
        boutonDeverrouiller.setDefaultButton(true);
        boutonDeverrouiller.setMaxWidth(Double.MAX_VALUE);
        boutonDeverrouiller.setPrefHeight(40);
        boutonDeverrouiller.getStyleClass().add("bouton-principal");

        // Ligne des liens : un lien à gauche, un à droite
        Hyperlink lienOuvrirFichier = new Hyperlink("Ouvrir un autre fichier");
        lienOuvrirFichier.getStyleClass().add("lien");

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        Hyperlink lienCreerCoffre = new Hyperlink("Créer un coffre");
        lienCreerCoffre.getStyleClass().add("lien");

        HBox ligneLiens = new HBox();
        ligneLiens.getChildren().addAll(lienOuvrirFichier, espace, lienCreerCoffre);

        // Colonne centrale
        VBox colonne = new VBox();
        colonne.getChildren().addAll(fondIcone, titre, nomFichier, libelleMotDePasse,
                champMotDePasse, messageErreur, boutonDeverrouiller, ligneLiens);
        colonne.setSpacing(8);
        colonne.setMaxWidth(340);
        colonne.setMaxHeight(Region.USE_PREF_SIZE);
        colonne.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(fondIcone, new Insets(0, 0, 10, 0));
        VBox.setMargin(libelleMotDePasse, new Insets(12, 0, 0, 0));
        VBox.setMargin(boutonDeverrouiller, new Insets(8, 0, 0, 0));
        VBox.setMargin(ligneLiens, new Insets(4, 0, 0, 0));

        // Pied de page
        Label mentionSecurite = new Label("Chiffrement AES-256-GCM, clé dérivée par PBKDF2");
        mentionSecurite.getStyleClass().add("mention");
        BorderPane.setAlignment(mentionSecurite, Pos.CENTER);
        BorderPane.setMargin(mentionSecurite, new Insets(20));

        // L'écran EST un BorderPane : on appelle directement ses méthodes
        setCenter(colonne);
        setBottom(mentionSecurite);

        essaisRestants = ESSAIS_MAX;

        boutonDeverrouiller.setOnAction(e -> verifierMotDePasse());

        champMotDePasse.textProperty().addListener((observable, ancien, nouveau) -> effacerErreur());
    }

    private void verifierMotDePasse() {
        String champ = champMotDePasse.getText();

        if (champ.isEmpty()) {
            return;
        } if (champ.equals(MDP_TEMP)) {
            Alert alerteInfo = new Alert(AlertType .INFORMATION);
            alerteInfo.setTitle("alerte mdp pareil que temp");
            alerteInfo.setHeaderText("le texte header");
            alerteInfo.setContentText("texte du content");
            alerteInfo.showAndWait();

            getScene().setRoot(new EcranPrincipal());
            return;
        } else {
            essaisRestants --;
            if (essaisRestants == 0) {
                Alert alertePlusEssais = new Alert(AlertType .ERROR);
                alertePlusEssais.setTitle("plus d'essais de dispo");
                alertePlusEssais.setHeaderText("c ciao");
                alertePlusEssais.setContentText("texte du content");
                alertePlusEssais.showAndWait();

                Platform.exit();
                return;
            }
            // il reste des essais
            champMotDePasse.clear();

            String unS = (essaisRestants > 1) ? "s" : "";

            String message = "Mot de passe incorrect. " + essaisRestants
                    + " essai" + unS + " restant" + unS + ".";
            afficherErreur(message);
        }
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setVisible(true);
        messageErreur.setManaged(true);
        if (! champMotDePasse.getStyleClass().contains("erreur")) {
            champMotDePasse.getStyleClass().add("erreur");
        }
    }

    private void effacerErreur() {
        messageErreur.setVisible(false);
        messageErreur.setManaged(false);
        if (champMotDePasse.getStyleClass().contains("erreur")) {
            champMotDePasse.getStyleClass().remove("erreur");
        }
    }


    /**
     * Place le curseur dans le champ du mot de passe.
     * À appeler une fois la fenêtre affichée.
     */
    public void donnerLeFocus() {
        champMotDePasse.requestFocus();
    }
}
