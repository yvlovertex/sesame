package fr.sesame.ihm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import fr.sesame.generateur.Generateur;
import fr.sesame.generateur.caracteres.Chiffres;
import fr.sesame.generateur.caracteres.JeuDeCaracteres;
import fr.sesame.generateur.caracteres.Majuscules;
import fr.sesame.generateur.caracteres.Minuscules;
import fr.sesame.generateur.caracteres.Symboles;
import fr.sesame.model.Entree;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Boîte de dialogue de saisie d'une entrée du coffre, pour en créer
 * une nouvelle ou pour modifier une entrée existante.
 * Elle produit une {@link Entree} quand l'utilisateur valide,
 * et {@code null} quand il annule.
 *
 * Elle embarque un générateur de mots de passe : les jeux de caractères
 * cochés sont passés au {@link Generateur} sous forme de stratégies.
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

    /** Longueur minimale acceptée. */
    private static final int LONGUEUR_MINI = 8;

    /** Longueur maximale acceptée. */
    private static final int LONGUEUR_MAXI = 64;

    /** Nombre de segments de la jauge de robustesse. */
    private static final int NB_SEGMENTS = 4;

    /** Durée de validité proposée par défaut pour un nouveau mot de passe, en mois. */
    private static final int VALIDITE_PAR_DEFAUT_MOIS = 12;

    /** Nom du site ou du service. */
    private TextField champNom;

    /** Identifiant ou adresse mail. */
    private TextField champIdentifiant;

    /** Mot de passe. */
    private TextField champMotDePasse;

    /** Catégorie de l'entrée. */
    private ComboBox<String> champCategorie;

    /** Date d'expiration du mot de passe (vide : n'expire pas). */
    private DatePicker champExpiration;

    /** Longueur demandée pour le mot de passe généré. */
    private int longueur;

    /** Affiche la longueur courante. */
    private Label etiquetteLongueur;

    /** Case du jeu des majuscules. */
    private CheckBox caseMajuscules;

    /** Case du jeu des minuscules. */
    private CheckBox caseMinuscules;

    /** Case du jeu des chiffres. */
    private CheckBox caseChiffres;

    /** Case du jeu des symboles. */
    private CheckBox caseSymboles;

    /** Case de retrait des caractères ambigus. */
    private CheckBox caseExclure;

    /** Les quatre segments de la jauge de robustesse. */
    private Region[] segments;

    /** Verdict affiché à droite de la jauge. */
    private Label mentionRobustesse;

    /** Le générateur, partagé par tous les tirages du dialogue. */
    private Generateur generateur;

    /** Identifiant technique conservé lors d'une modification. */
    private final int idEntree;

    /**
     * Construit le dialogue de création d'une nouvelle entrée.
     *
     * @param categories les catégories proposées
     */
    public DialogueEntree(List<String> categories) {
        this(null, categories);
    }

    /**
     * Construit le dialogue de modification d'une entrée existante :
     * les champs sont préremplis avec ses valeurs.
     *
     * @param aModifier  l'entrée à modifier, ou {@code null} pour en créer une nouvelle
     * @param categories les catégories proposées
     */
    public DialogueEntree(Entree aModifier, List<String> categories) {
        if (aModifier == null) {
            setTitle("Nouvelle entrée");
            setHeaderText("Ajouter une entrée au coffre");
            idEntree = Entree.ID_NON_ENREGISTRE;
        } else {
            setTitle("Modifier l'entrée");
            setHeaderText("Modifier " + aModifier.getSite());
            idEntree = aModifier.getId();
        }

        generateur = new Generateur();
        longueur = 20;

        champNom = new TextField();
        champNom.setPromptText("nom du site");
        champNom.getStyleClass().add("champ");

        champIdentifiant = new TextField();
        champIdentifiant.setPromptText("l'identifiant/mail");
        champIdentifiant.getStyleClass().add("champ");

        champMotDePasse = new TextField();
        champMotDePasse.setPromptText("le mot de passe");
        champMotDePasse.getStyleClass().add("champ");

        Button boutonGenerer = new Button("Générer");
        boutonGenerer.getStyleClass().add("bouton-secondaire");
        boutonGenerer.setOnAction(e -> genererMotDePasse());

        HBox ligneMotDePasse = new HBox(champMotDePasse, boutonGenerer);
        ligneMotDePasse.setSpacing(8);
        HBox.setHgrow(champMotDePasse, Priority.ALWAYS);

        champCategorie = new ComboBox<>();
        champCategorie.getItems().addAll(categories);
        champCategorie.setPromptText("Aucune");
        if (!categories.isEmpty()) {
            champCategorie.setValue(categories.get(0));
        }
        champCategorie.setMaxWidth(Double.MAX_VALUE);

        champExpiration = new DatePicker(LocalDate.now().plusMonths(VALIDITE_PAR_DEFAUT_MOIS));
        champExpiration.setPromptText("jamais");
        champExpiration.setMaxWidth(Double.MAX_VALUE);

        Button boutonSansExpiration = new Button("Jamais");
        boutonSansExpiration.getStyleClass().add("bouton-secondaire");
        boutonSansExpiration.setOnAction(e -> champExpiration.setValue(null));

        HBox ligneExpiration = new HBox(champExpiration, boutonSansExpiration);
        ligneExpiration.setSpacing(8);
        HBox.setHgrow(champExpiration, Priority.ALWAYS);

        Label libelleNom = new Label("Nom");
        libelleNom.getStyleClass().add("libelle");
        Label libelleIdentifiant = new Label("Identifiant");
        libelleIdentifiant.getStyleClass().add("libelle");
        Label libelleMotDePasse = new Label("Mot de passe");
        libelleMotDePasse.getStyleClass().add("libelle");
        Label libelleCategorie = new Label("Catégorie");
        libelleCategorie.getStyleClass().add("libelle");
        Label libelleExpiration = new Label("Expire le");
        libelleExpiration.getStyleClass().add("libelle");

        ColumnConstraints colonneLibelles = new ColumnConstraints();
        ColumnConstraints colonneChamps = new ColumnConstraints();
        colonneChamps.setHgrow(Priority.ALWAYS);

        GridPane grille = new GridPane();
        grille.setHgap(12);
        grille.setVgap(10);
        grille.getColumnConstraints().addAll(colonneLibelles, colonneChamps);
        grille.add(libelleNom, 0, 0);
        grille.add(champNom, 1, 0);
        grille.add(libelleIdentifiant, 0, 1);
        grille.add(champIdentifiant, 1, 1);
        grille.add(libelleMotDePasse, 0, 2);
        grille.add(ligneMotDePasse, 1, 2);
        grille.add(construireJauge(), 1, 3);
        grille.add(construireOptions(), 0, 4, 2, 1);
        grille.add(libelleCategorie, 0, 5);
        grille.add(champCategorie, 1, 5);
        grille.add(libelleExpiration, 0, 6);
        grille.add(ligneExpiration, 1, 6);

        getDialogPane().setContent(grille);
        getDialogPane().getButtonTypes().addAll(ANNULER, ENREGISTRER);
        setResizable(true);
        getDialogPane().getStylesheets()
                .add(getClass().getResource("/fr/sesame/css/style.css").toExternalForm());

        // Interdit de valider tant que le nom est vide
        getDialogPane().lookupButton(ENREGISTRER)
                .disableProperty()
                .bind(champNom.textProperty().isEmpty());

        if (aModifier != null) {
            preremplir(aModifier);
        }

        // Explique au dialogue comment fabriquer une Entree à partir des champs
        setResultConverter(bouton -> {
            if (bouton != ENREGISTRER) {
                return null;
            }
            return new Entree(idEntree,
                              champNom.getText(),
                              champIdentifiant.getText(),
                              champMotDePasse.getText(),
                              champCategorie.getValue() == null ? "" : champCategorie.getValue(),
                              champExpiration.getValue());
        });

        mettreAJourJauge();
    }

    /**
     * Recopie les valeurs d'une entrée existante dans les champs.
     *
     * @param entree l'entrée à modifier
     */
    private void preremplir(Entree entree) {
        champNom.setText(entree.getSite());
        champIdentifiant.setText(entree.getIdentifiant());
        champMotDePasse.setText(entree.getMotDePasse());

        // Une catégorie inconnue de la liste y est ajoutée pour ne pas la perdre
        String categorie = entree.getCategorie();
        if (categorie == null || categorie.isBlank()) {
            champCategorie.setValue(null);
        } else {
            if (!champCategorie.getItems().contains(categorie)) {
                champCategorie.getItems().add(categorie);
            }
            champCategorie.setValue(categorie);
        }

        champExpiration.setValue(entree.getDateExpiration());
    }

    /**
     * Construit la jauge de robustesse et son verdict.
     *
     * @return la ligne prête à être posée dans la grille
     */
    private HBox construireJauge() {
        segments = new Region[NB_SEGMENTS];
        HBox ligneSegments = new HBox();
        ligneSegments.setSpacing(6);

        for (int i = 0; i < NB_SEGMENTS; i++) {
            segments[i] = new Region();
            segments[i].getStyleClass().add("segment-jauge");
            HBox.setHgrow(segments[i], Priority.ALWAYS);
            ligneSegments.getChildren().add(segments[i]);
        }
        HBox.setHgrow(ligneSegments, Priority.ALWAYS);

        mentionRobustesse = new Label();
        mentionRobustesse.getStyleClass().add("mention");

        HBox ligne = new HBox(ligneSegments, mentionRobustesse);
        ligne.setSpacing(12);
        ligne.setAlignment(Pos.CENTER_LEFT);
        return ligne;
    }

    /**
     * Construit l'encadré gris des options du générateur.
     *
     * @return l'encadré prêt à être posé dans la grille
     */
    private VBox construireOptions() {
        Label libelleLongueur = new Label("Longueur");
        libelleLongueur.getStyleClass().add("libelle");

        etiquetteLongueur = new Label(String.valueOf(longueur));
        etiquetteLongueur.getStyleClass().add("gras");

        Button boutonMoins = new Button("-");
        boutonMoins.getStyleClass().add("bouton-carre");
        boutonMoins.setOnAction(e -> changerLongueur(-1));

        Button boutonPlus = new Button("+");
        boutonPlus.getStyleClass().add("bouton-carre");
        boutonPlus.setOnAction(e -> changerLongueur(1));

        HBox ligneLongueur = new HBox(libelleLongueur, boutonMoins,
                                      etiquetteLongueur, boutonPlus);
        ligneLongueur.setSpacing(10);
        ligneLongueur.setAlignment(Pos.CENTER_LEFT);

        caseMajuscules = nouvelleCase("Majuscules");
        caseMinuscules = nouvelleCase("Minuscules");
        caseChiffres = nouvelleCase("Chiffres");
        caseSymboles = nouvelleCase("Symboles");
        caseExclure = nouvelleCase("Exclure 0, O, l, 1");

        GridPane grilleCases = new GridPane();
        grilleCases.setHgap(40);
        grilleCases.setVgap(10);
        grilleCases.add(caseMajuscules, 0, 0);
        grilleCases.add(caseMinuscules, 1, 0);
        grilleCases.add(caseChiffres, 0, 1);
        grilleCases.add(caseSymboles, 1, 1);
        grilleCases.add(caseExclure, 0, 2);

        VBox encadreOptions = new VBox(ligneLongueur, grilleCases);
        encadreOptions.setSpacing(14);
        encadreOptions.setPadding(new Insets(16));
        encadreOptions.getStyleClass().add("encadre");
        return encadreOptions;
    }

    /**
     * Crée une case à cocher, cochée, qui rafraîchit la jauge quand on y touche.
     *
     * @param libelle le texte affiché à côté de la case
     * @return la case prête à l'emploi
     */
    private CheckBox nouvelleCase(String libelle) {
        CheckBox caseACocher = new CheckBox(libelle);
        caseACocher.setSelected(true);
        caseACocher.selectedProperty().addListener((obs, ancien, nouveau) -> mettreAJourJauge());
        return caseACocher;
    }

    /**
     * Ajoute un pas à la longueur demandée, en restant dans les bornes.
     *
     * @param pas +1 ou -1
     */
    private void changerLongueur(int pas) {
        int nouvelleLongueur = longueur + pas;
        if (nouvelleLongueur < LONGUEUR_MINI || nouvelleLongueur > LONGUEUR_MAXI) {
            return;
        }
        longueur = nouvelleLongueur;
        etiquetteLongueur.setText(String.valueOf(longueur));
        mettreAJourJauge();
    }

    /**
     * Rassemble les stratégies correspondant aux cases cochées.
     *
     * @return la liste des jeux de caractères retenus
     */
    private List<JeuDeCaracteres> jeuxChoisis() {
        List<JeuDeCaracteres> jeux = new ArrayList<>();
        if (caseMajuscules.isSelected()) {
            jeux.add(new Majuscules());
        }
        if (caseMinuscules.isSelected()) {
            jeux.add(new Minuscules());
        }
        if (caseChiffres.isSelected()) {
            jeux.add(new Chiffres());
        }
        if (caseSymboles.isSelected()) {
            jeux.add(new Symboles());
        }
        return jeux;
    }

    /**
     * Tire un mot de passe et le place dans le champ.
     */
    private void genererMotDePasse() {
        String motDePasse = generateur.generer(jeuxChoisis(), longueur,
                                               caseExclure.isSelected());
        champMotDePasse.setText(motDePasse);
        mettreAJourJauge();
    }

    /**
     * Recalcule l'entropie et redessine la jauge de robustesse.
     */
    private void mettreAJourJauge() {
        double bits = generateur.entropie(jeuxChoisis(), longueur,
                                          caseExclure.isSelected());

        int remplis;
        String verdict;
        if (bits == 0) {
            remplis = 0;
            verdict = "Aucun jeu de caractères";
        } else if (bits < 50) {
            remplis = 1;
            verdict = "Faible";
        } else if (bits < 70) {
            remplis = 2;
            verdict = "Moyen";
        } else if (bits < 100) {
            remplis = 3;
            verdict = "Bon";
        } else {
            remplis = 4;
            verdict = "Excellent";
        }

        for (int i = 0; i < NB_SEGMENTS; i++) {
            if (i < remplis) {
                if (!segments[i].getStyleClass().contains("rempli")) {
                    segments[i].getStyleClass().add("rempli");
                }
            } else {
                segments[i].getStyleClass().remove("rempli");
            }
        }

        if (remplis == 0) {
            mentionRobustesse.setText(verdict);
        } else {
            mentionRobustesse.setText(verdict + ", " + Math.round(bits) + " bits");
        }
    }
}
