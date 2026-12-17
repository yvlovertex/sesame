package fr.sesame.ihm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import fr.sesame.model.Entree;
import fr.sesame.model.RechercheExpiration;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Boîte de dialogue qui liste les mots de passe dont la validité
 * expire avant une période choisie par l'utilisateur.
 *
 * L'utilisateur choisit une période toute faite (7 jours, 1 mois...)
 * ou une date précise ; la liste se met à jour aussitôt.
 *
 * @author Julyan KLEIN
 */
public class DialogueExpirations extends Dialog<Void> {

    /** Bouton de fermeture. */
    private static final ButtonType FERMER =
            new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);

    /** Classe CSS du bouton de période sélectionné. */
    private static final String STYLE_CHOISI = "choisi";

    /** Toutes les entrées du coffre, parmi lesquelles on cherche. */
    private final Collection<Entree> entrees;

    /** Date limite de la recherche. */
    private DatePicker champLimite;

    /** Boutons des périodes toutes faites. */
    private List<Button> boutonsPeriode;

    /** Résumé du résultat (« 2 mots de passe expirent avant le... »). */
    private Label resume;

    /** Table des entrées trouvées. */
    private TableView<Entree> tableResultats;

    /**
     * Construit le dialogue.
     *
     * @param entrees les entrées du coffre
     */
    public DialogueExpirations(Collection<Entree> entrees) {
        this.entrees = entrees;

        setTitle("Expirations");
        setHeaderText("Mots de passe qui expirent bientôt");

        Label libellePeriode = new Label("Expirent dans moins de");
        libellePeriode.getStyleClass().add("libelle");

        boutonsPeriode = new ArrayList<>();
        HBox lignePeriodes = new HBox(8,
                nouveauBoutonPeriode("7 jours", LocalDate.now().plusDays(7)),
                nouveauBoutonPeriode("1 mois", LocalDate.now().plusMonths(1)),
                nouveauBoutonPeriode("3 mois", LocalDate.now().plusMonths(3)),
                nouveauBoutonPeriode("1 an", LocalDate.now().plusYears(1)));

        Label libelleDate = new Label("ou avant le");
        libelleDate.getStyleClass().add("libelle");

        champLimite = new DatePicker();
        champLimite.valueProperty().addListener((obs, ancienne, nouvelle) -> rechercher());

        HBox ligneDate = new HBox(10, libelleDate, champLimite);
        ligneDate.setAlignment(Pos.CENTER_LEFT);

        resume = new Label();
        resume.getStyleClass().add("gras");

        tableResultats = construireTable();
        VBox.setVgrow(tableResultats, Priority.ALWAYS);

        VBox contenu = new VBox(10, libellePeriode, lignePeriodes, ligneDate, resume, tableResultats);
        contenu.setPrefSize(560, 420);

        getDialogPane().setContent(contenu);
        getDialogPane().getButtonTypes().add(FERMER);
        getDialogPane().getStylesheets()
                .add(getClass().getResource("/fr/sesame/css/style.css").toExternalForm());
        setResizable(true);

        // Période proposée à l'ouverture : un mois
        boutonsPeriode.get(1).fire();
    }

    /**
     * Crée un bouton qui règle la date limite sur une période toute faite.
     *
     * @param texte  le texte du bouton
     * @param limite la date limite correspondante
     * @return le bouton, déjà ajouté à {@link #boutonsPeriode}
     */
    private Button nouveauBoutonPeriode(String texte, LocalDate limite) {
        Button bouton = new Button(texte);
        bouton.getStyleClass().add("bouton-choix");
        bouton.setOnAction(e -> {
            // rechercher() démarque tous les boutons : on marque celui-ci après
            champLimite.setValue(limite);
            if (!bouton.getStyleClass().contains(STYLE_CHOISI)) {
                bouton.getStyleClass().add(STYLE_CHOISI);
            }
        });
        boutonsPeriode.add(bouton);
        return bouton;
    }

    /**
     * Construit la table des résultats : site, identifiant et date colorée.
     *
     * @return la table, vide
     */
    private TableView<Entree> construireTable() {
        TableView<Entree> table = new TableView<>();

        TableColumn<Entree, String> colonneSite = new TableColumn<>("Site");
        colonneSite.setCellValueFactory(new PropertyValueFactory<>("site"));

        TableColumn<Entree, String> colonneIdentifiant = new TableColumn<>("Identifiant");
        colonneIdentifiant.setCellValueFactory(new PropertyValueFactory<>("identifiant"));

        TableColumn<Entree, Entree> colonneExpiration = new TableColumn<>("Expiration");
        colonneExpiration.setCellValueFactory(donnees -> new ReadOnlyObjectWrapper<>(donnees.getValue()));
        colonneExpiration.setCellFactory(colonne -> new TableCell<>() {
            /**
             * Affiche la date d'expiration, colorée selon qu'elle est proche ou dépassée.
             *
             * @param entree l'entrée de la ligne
             * @param vide   true si la ligne est vide
             */
            @Override
            protected void updateItem(Entree entree, boolean vide) {
                super.updateItem(entree, vide);
                AffichageExpiration.afficher(this, vide ? null : entree, LocalDate.now());
            }
        });
        colonneExpiration.setSortable(false);

        table.getColumns().add(colonneSite);
        table.getColumns().add(colonneIdentifiant);
        table.getColumns().add(colonneExpiration);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Aucun mot de passe n'expire avant cette date."));
        return table;
    }

    /**
     * Relance la recherche avec la date limite courante
     * et met à jour la table et le résumé.
     */
    private void rechercher() {
        LocalDate limite = champLimite.getValue();
        if (limite == null) {
            tableResultats.getItems().clear();
            resume.setText("Choisissez une période.");
            return;
        }

        // Une date choisie à la main ne correspond plus à un bouton
        for (Button bouton : boutonsPeriode) {
            bouton.getStyleClass().remove(STYLE_CHOISI);
        }

        List<Entree> trouvees = RechercheExpiration.expirantAvant(entrees, limite);
        tableResultats.getItems().setAll(trouvees);

        String pluriel = trouvees.size() > 1 ? "s" : "";
        resume.setText(trouvees.size() + " mot" + pluriel + " de passe expire"
                + (trouvees.size() > 1 ? "nt" : "") + " avant le "
                + AffichageExpiration.formater(limite));
    }
}
