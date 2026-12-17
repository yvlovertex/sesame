package fr.sesame.ihm;

import java.util.List;
import java.util.Optional;

import fr.sesame.model.Entree;
import fr.sesame.model.GestionnaireCategories;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Boîte de dialogue de gestion des catégories : l'utilisateur peut en
 * ajouter, en renommer et en supprimer. Les règles (noms vides, doublons...)
 * et la mise à jour des entrées sont confiées au {@link GestionnaireCategories}.
 *
 * @author Julyan KLEIN
 */
public class DialogueCategories extends Dialog<Void> {

    /** Bouton de fermeture. */
    private static final ButtonType FERMER =
            new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);

    /** Chemin de la feuille de style, appliquée aussi aux petites fenêtres ouvertes d'ici. */
    private static final String STYLE = "/fr/sesame/css/style.css";

    /** Les catégories et leurs règles. */
    private final GestionnaireCategories gestionnaire;

    /** Les entrées du coffre, mises à jour lors d'un renommage ou d'une suppression. */
    private final List<Entree> entrees;

    /** Liste affichée des catégories. */
    private ListView<String> listeVue;

    /** Champ du nom de la catégorie à ajouter. */
    private TextField champNouvelle;

    /** Message d'erreur (nom vide, doublon...), caché quand tout va bien. */
    private Label messageErreur;

    /**
     * Construit le dialogue.
     *
     * @param gestionnaire les catégories à gérer
     * @param entrees      les entrées du coffre
     */
    public DialogueCategories(GestionnaireCategories gestionnaire, List<Entree> entrees) {
        this.gestionnaire = gestionnaire;
        this.entrees = entrees;

        setTitle("Catégories");
        setHeaderText("Gérer les catégories");

        listeVue = new ListView<>();
        listeVue.setCellFactory(liste -> new CelluleCategorie());
        listeVue.setPlaceholder(new Label("Aucune catégorie."));
        listeVue.setPrefHeight(240);
        VBox.setVgrow(listeVue, Priority.ALWAYS);

        Button boutonRenommer = new Button("Renommer");
        boutonRenommer.getStyleClass().add("bouton-secondaire");
        boutonRenommer.disableProperty().bind(listeVue.getSelectionModel().selectedItemProperty().isNull());
        boutonRenommer.setOnAction(e -> renommer());

        Button boutonSupprimer = new Button("Supprimer");
        boutonSupprimer.getStyleClass().add("bouton-danger");
        boutonSupprimer.disableProperty().bind(listeVue.getSelectionModel().selectedItemProperty().isNull());
        boutonSupprimer.setOnAction(e -> supprimer());

        HBox ligneActions = new HBox(8, boutonRenommer, boutonSupprimer);

        Label libelleNouvelle = new Label("Nouvelle catégorie");
        libelleNouvelle.getStyleClass().add("libelle");

        champNouvelle = new TextField();
        champNouvelle.setPromptText("nom de la catégorie");
        champNouvelle.getStyleClass().add("champ");
        champNouvelle.setOnAction(e -> ajouter());
        champNouvelle.textProperty().addListener((obs, ancien, nouveau) -> cacherErreur());

        Button boutonAjouter = new Button("Ajouter");
        boutonAjouter.getStyleClass().add("bouton-secondaire");
        boutonAjouter.disableProperty().bind(champNouvelle.textProperty().isEmpty());
        boutonAjouter.setOnAction(e -> ajouter());

        HBox ligneAjout = new HBox(8, champNouvelle, boutonAjouter);
        ligneAjout.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(champNouvelle, Priority.ALWAYS);

        messageErreur = new Label();
        messageErreur.getStyleClass().add("message-erreur");
        cacherErreur();

        VBox contenu = new VBox(10, listeVue, ligneActions, libelleNouvelle, ligneAjout, messageErreur);
        contenu.setPrefWidth(420);

        getDialogPane().setContent(contenu);
        getDialogPane().getButtonTypes().add(FERMER);
        getDialogPane().getStylesheets().add(getClass().getResource(STYLE).toExternalForm());
        setResizable(true);

        rafraichir(null);
    }

    /**
     * Ajoute la catégorie saisie, ou affiche pourquoi c'est impossible.
     */
    private void ajouter() {
        try {
            String ajoutee = gestionnaire.ajouter(champNouvelle.getText());
            champNouvelle.clear();
            rafraichir(ajoutee);
        } catch (IllegalArgumentException erreur) {
            afficherErreur(erreur.getMessage());
        }
    }

    /**
     * Demande un nouveau nom pour la catégorie sélectionnée et la renomme,
     * ainsi que toutes les entrées qui l'utilisent.
     */
    private void renommer() {
        String ancien = listeVue.getSelectionModel().getSelectedItem();
        if (ancien == null) {
            return;
        }
        TextInputDialog saisie = new TextInputDialog(ancien);
        saisie.setTitle("Renommer");
        saisie.setHeaderText("Renommer « " + ancien + " »");
        saisie.setContentText("Nouveau nom :");
        saisie.getDialogPane().getStylesheets().add(getClass().getResource(STYLE).toExternalForm());

        Optional<String> nouveau = saisie.showAndWait();
        if (nouveau.isEmpty()) {
            return;
        }
        try {
            gestionnaire.renommer(ancien, nouveau.get(), entrees);
            rafraichir(nouveau.get().strip());
        } catch (IllegalArgumentException erreur) {
            afficherErreur(erreur.getMessage());
        }
    }

    /**
     * Supprime la catégorie sélectionnée, après confirmation si des entrées l'utilisent.
     */
    private void supprimer() {
        String nom = listeVue.getSelectionModel().getSelectedItem();
        if (nom == null) {
            return;
        }
        int utilisees = GestionnaireCategories.compterEntrees(nom, entrees);
        if (utilisees > 0) {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Supprimer une catégorie");
            confirmation.setHeaderText("Supprimer « " + nom + " » ?");
            confirmation.setContentText(utilisees + (utilisees > 1 ? " entrées passeront" : " entrée passera")
                    + " sans catégorie. Elles ne sont pas supprimées.");
            confirmation.getDialogPane().getStylesheets().add(getClass().getResource(STYLE).toExternalForm());
            Optional<ButtonType> reponse = confirmation.showAndWait();
            if (reponse.isEmpty() || reponse.get() != ButtonType.OK) {
                return;
            }
        }
        gestionnaire.supprimer(nom, entrees);
        rafraichir(null);
    }

    /**
     * Recharge la liste affichée depuis le gestionnaire.
     *
     * @param aSelectionner la catégorie à sélectionner ensuite, ou {@code null}
     */
    private void rafraichir(String aSelectionner) {
        listeVue.getItems().setAll(gestionnaire.getCategories());
        if (aSelectionner != null) {
            listeVue.getSelectionModel().select(aSelectionner);
        }
        cacherErreur();
    }

    /**
     * Affiche un message d'erreur sous le champ de saisie.
     *
     * @param message le texte à afficher
     */
    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setVisible(true);
        messageErreur.setManaged(true);
    }

    /**
     * Cache le message d'erreur.
     */
    private void cacherErreur() {
        messageErreur.setVisible(false);
        messageErreur.setManaged(false);
    }

    /**
     * Ligne de la liste : le nom de la catégorie à gauche,
     * son nombre d'entrées à droite.
     */
    private class CelluleCategorie extends ListCell<String> {

        /** Nom de la catégorie. */
        private final Label nom = new Label();

        /** Nombre d'entrées de la catégorie. */
        private final Label nombre = new Label();

        /** La ligne complète. */
        private final HBox ligne;

        /**
         * Construit une cellule vide.
         */
        CelluleCategorie() {
            nombre.getStyleClass().add("libelle");
            Region espace = new Region();
            HBox.setHgrow(espace, Priority.ALWAYS);
            ligne = new HBox(nom, espace, nombre);
            ligne.setAlignment(Pos.CENTER_LEFT);
        }

        /**
         * Affiche le nom de la catégorie et son nombre d'entrées.
         *
         * @param categorie le nom de la catégorie
         * @param vide      true si la ligne est vide
         */
        @Override
        protected void updateItem(String categorie, boolean vide) {
            super.updateItem(categorie, vide);
            setText(null);
            if (vide || categorie == null) {
                setGraphic(null);
                return;
            }
            int n = GestionnaireCategories.compterEntrees(categorie, entrees);
            nom.setText(categorie);
            nombre.setText(n + (n > 1 ? " entrées" : " entrée"));
            setGraphic(ligne);
        }
    }
}
