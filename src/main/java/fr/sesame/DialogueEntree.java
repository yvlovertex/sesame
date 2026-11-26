package fr.sesame;

import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/**
 * Boîte de dialogue de saisie d'une entrée du coffre.
 * Elle produit une {@link Entree} quand l'utilisateur valide,
 * et {@code null} quand il annule.
 *
 * @author Julyan KLEIN
 */
public class DialogueEntree extends Dialog<Entree> {

    /** Bouton de validation. */
    private static final ButtonType ENREGISTRER =
            new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);

    /** Bouton d'abandon. */
    private static final ButtonType ANNULER =
            new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);

    /** Nom du site ou du service. */
    private TextField champNom;

    /** Identifiant ou adresse mail. */
    private TextField champIdentifiant;

    /** Mot de passe. */
    private TextField champMotDePasse;

    /** Catégorie de l'entrée. */
    private ComboBox<String> champCategorie;

    /**
     * Construit le dialogue de création d'une nouvelle entrée.
     */
    public DialogueEntree() {
        setTitle("Nouvelle entrée");
        setHeaderText("Ajouter une entrée au coffre");

        champNom = new TextField();
        champNom.setPromptText("nom du site");
        champNom.getStyleClass().add("champ");

        champIdentifiant = new TextField();
        champIdentifiant.setPromptText("l'identifiant/mail");
        champIdentifiant.getStyleClass().add("champ");

        champMotDePasse = new TextField();
        champMotDePasse.setPromptText("le mot de passe");
        champMotDePasse.getStyleClass().add("champ");

        champCategorie = new ComboBox<>();
        champCategorie.getItems().addAll("Web", "Serveurs", "École", "Banque");
        champCategorie.setValue("Web");
        champCategorie.setMaxWidth(Double.MAX_VALUE);

        Label libelleNom = new Label("Nom");
        libelleNom.getStyleClass().add("libelle");
        Label libelleIdentifiant = new Label("Identifiant");
        libelleIdentifiant.getStyleClass().add("libelle");
        Label libelleMotDePasse = new Label("Mot de passe");
        libelleMotDePasse.getStyleClass().add("libelle");
        Label libelleCategorie = new Label("Catégorie");
        libelleCategorie.getStyleClass().add("libelle");

        GridPane grille = new GridPane();
        grille.setHgap(12);
        grille.setVgap(10);
        grille.add(libelleNom, 0, 0);
        grille.add(champNom, 1, 0);
        grille.add(libelleIdentifiant, 0, 1);
        grille.add(champIdentifiant, 1, 1);
        grille.add(libelleMotDePasse, 0, 2);
        grille.add(champMotDePasse, 1, 2);
        grille.add(libelleCategorie, 0, 3);
        grille.add(champCategorie, 1, 3);

        getDialogPane().setContent(grille);
        getDialogPane().getButtonTypes().addAll(ANNULER, ENREGISTRER);
        getDialogPane().getStylesheets()
                .add(getClass().getResource("css/style.css").toExternalForm());

        // 7.6 : interdit de valider tant que le nom est vide
        getDialogPane().lookupButton(ENREGISTRER)
                .disableProperty()
                .bind(champNom.textProperty().isEmpty());

        // 7.4 : explique au dialogue comment fabriquer une Entree
        setResultConverter(bouton -> {
            if (bouton != ENREGISTRER) {
                return null;
            }
            return new Entree(champNom.getText(),
                              champIdentifiant.getText(),
                              champMotDePasse.getText(),
                              champCategorie.getValue());
        });
    }
}
