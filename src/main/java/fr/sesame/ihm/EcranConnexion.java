package fr.sesame.ihm;

import fr.sesame.service.Coffre;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import java.io.IOException;
import fr.sesame.persistance.CheminsCoffre;

/**
 * Écran de connexion : demande le mot de passe maître pour déverrouiller le coffre.
 * Cette classe hérite de {@link BorderPane} : l'écran EST un BorderPane, avec
 * le formulaire au centre et la mention de sécurité en bas.
 *
 * @author Julyan KLEIN
 * @author Pierre PUGET
 */
public class EcranConnexion extends BorderPane {

    /** Champ de saisie du mot de passe maître. */
    private PasswordField champMotDePasse;

    /** Message affiché sous le champ quand le mot de passe est faux (caché au départ). */
    private Label messageErreur;

    /** Bouton qui lance la vérification du mot de passe. */
    private Button boutonDeverrouiller;

    /** Nombre d'essais accordés avant de fermer l'application. */
    private static final int ESSAIS_MAX = 3;

    /** Second champ, affiché uniquement à la création du coffre. */
    private PasswordField champConfirmation;

    /** Vrai quand aucun coffre n'existe encore : l'écran sert alors à le créer. */
    private boolean modeCreation;

    /** Nombre d'essais encore permis. */
    private int essaisRestants;

    /**
     * Construit l'écran de connexion et range tous ses composants.
     */
    public EcranConnexion() {

        try {
            modeCreation = !CheminsCoffre.existe();
        } catch (IOException e) {
            modeCreation = false;
        }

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
        Label titre = new Label(modeCreation ? "Créer le coffre" : "Déverrouiller le coffre");
        titre.getStyleClass().add("titre");

        Label nomFichier = new Label(CheminsCoffre.NOM_COFFRE + ".db");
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

        boutonDeverrouiller = new Button(modeCreation ? "Créer le coffre" : "Déverrouiller");
        boutonDeverrouiller.setDefaultButton(true);
        boutonDeverrouiller.setMaxWidth(Double.MAX_VALUE);
        boutonDeverrouiller.setPrefHeight(40);
        boutonDeverrouiller.getStyleClass().add("bouton-principal");

        // Colonne centrale
        VBox colonne = new VBox();
        colonne.getChildren().addAll(fondIcone, titre, nomFichier, libelleMotDePasse,
                champMotDePasse);

        if (modeCreation) {
            Label libelleConfirmation = new Label("Confirmer le mot de passe");
            libelleConfirmation.getStyleClass().add("libelle");

            champConfirmation = new PasswordField();
            champConfirmation.setPrefHeight(40);
            champConfirmation.setMaxWidth(Double.MAX_VALUE);
            champConfirmation.getStyleClass().add("champ");

            colonne.getChildren().addAll(libelleConfirmation, champConfirmation);
            VBox.setMargin(libelleConfirmation, new Insets(12, 0, 0, 0));
        }

        colonne.getChildren().addAll(messageErreur, boutonDeverrouiller);
        colonne.setSpacing(8);
        colonne.setMaxWidth(340);
        colonne.setMaxHeight(Region.USE_PREF_SIZE);
        colonne.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(fondIcone, new Insets(0, 0, 10, 0));
        VBox.setMargin(libelleMotDePasse, new Insets(12, 0, 0, 0));
        VBox.setMargin(boutonDeverrouiller, new Insets(8, 0, 0, 0));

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

    /**
     * Valide le formulaire : crée le coffre si aucun n'existe encore
     * (après avoir vérifié la confirmation), puis l'ouvre.
     */
    private void verifierMotDePasse() {
        String saisie = champMotDePasse.getText();
        if (saisie.isEmpty()) {
            return;
        }

        if (modeCreation) {
            if (!saisie.equals(champConfirmation.getText())) {
                afficherErreur("Les deux mots de passe ne sont pas identiques.");
                return;
            }
            try {
                Coffre.creer(saisie);
            } catch (Exception e) {
                afficherErreur("Création impossible : " + e.getMessage());
                return;
            }
        }

        ouvrirCoffre(saisie);
    }

    /**
     * Ouvre le coffre et passe à l'écran principal, ou décompte un essai.
     *
     * @param saisie le mot de passe maître saisi
     */
    private void ouvrirCoffre(String saisie) {
        Coffre coffre;
        try {
            coffre = Coffre.ouvrir(saisie);
        } catch (Exception e) {
            essaisRestants--;
            if (essaisRestants == 0) {
                fermerApresTropDEssais();
                return;
            }
            champMotDePasse.clear();
            String pluriel = (essaisRestants > 1) ? "s" : "";
            afficherErreur("Mot de passe incorrect. " + essaisRestants
                    + " essai" + pluriel + " restant" + pluriel + ".");
            return;
        }
        getScene().setRoot(new EcranPrincipal(coffre));
    }

    /**
     * Prévient l'utilisateur que le nombre d'essais est épuisé, puis ferme l'application.
     */
    private void fermerApresTropDEssais() {
        Alert alerte = new Alert(AlertType.ERROR);
        alerte.setTitle("Sésame");
        alerte.setHeaderText("Trop de tentatives");
        alerte.setContentText("Le mot de passe maître est incorrect " + ESSAIS_MAX
                + " fois de suite. Sésame va se fermer.");
        alerte.getDialogPane().getStylesheets()
                .add(getClass().getResource("/fr/sesame/css/style.css").toExternalForm());
        alerte.showAndWait();
        Platform.exit();
    }

    /**
     * Affiche un message d'erreur sous le champ et le borde de rouge.
     *
     * @param message le texte à afficher
     */
    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setVisible(true);
        messageErreur.setManaged(true);
        if (! champMotDePasse.getStyleClass().contains("erreur")) {
            champMotDePasse.getStyleClass().add("erreur");
        }
    }

    /**
     * Cache le message d'erreur et rend au champ son aspect normal.
     */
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
