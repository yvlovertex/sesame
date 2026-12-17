package fr.sesame.ihm;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import fr.sesame.model.Categories;
import fr.sesame.model.Entree;
import fr.sesame.model.GestionnaireCategories;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.InputEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Window;
import javafx.util.Duration;
import fr.sesame.service.Coffre;
import java.sql.SQLException;
import fr.sesame.persistance.CheminsCoffre;
import java.util.ArrayList;
import java.util.List;

/**
 * Fenêtre principale : liste des entrées du coffre, panneau de détail
 * de l'entrée sélectionnée et actions sur cette entrée.
 *
 * @author Julyan KLEIN
 * @author Pierre PUGET
 */
public class EcranPrincipal extends BorderPane {

    /** Le coffre ouvert, source de toutes les données affichées. */
    private final Coffre coffre;

    /** Durée pendant laquelle un mot de passe copié reste dans le presse-papiers. */
    private static final Duration DELAI_PRESSE_PAPIERS = Duration.seconds(15);

    /** Durée d'inactivité au bout de laquelle le coffre se verrouille tout seul, en secondes. */
    private static final int DELAI_VERROUILLAGE_SECONDES = 5 * 60;

    /** Texte affiché à la place d'un mot de passe. */
    private static final String MASQUE = "••••••••";

    /** Largeur de la barre latérale, qui ne change pas avec la fenêtre. */
    private static final double LARGEUR_BARRE_LATERALE = 210;

    /** Largeur du panneau de détail, qui ne change pas avec la fenêtre. */
    private static final double LARGEUR_PANNEAU_DETAIL = 270;

    /**
     * Largeur de fenêtre en dessous de laquelle la colonne « Catégorie » est masquée :
     * la catégorie reste visible dans la barre latérale et le panneau de détail.
     */
    private static final double LARGEUR_FENETRE_SANS_CATEGORIE = 1050;

    /** Classe CSS de la catégorie affichée dans la barre latérale. */
    private static final String STYLE_ACTIF = "actif";

    /** Toutes les entrées du coffre : c'est cette liste qu'on modifie. */
    private ObservableList<Entree> entrees;

    /** Les entrées de la catégorie choisie : c'est cette liste que la table affiche. */
    private FilteredList<Entree> entreesFiltrees;

    /** Les catégories que l'utilisateur peut choisir, et leurs règles de gestion. */
    private GestionnaireCategories gestionnaireCategories;

    /** Catégorie affichée, ou {@code null} pour toutes les entrées ({@code ""} : sans catégorie). */
    private String categorieAffichee;

    /** Zone de la barre latérale qui contient la liste des catégories. */
    private VBox listeCategories;

    /** Titre de la zone centrale : « Toutes les entrées » ou le nom de la catégorie. */
    private Label titreSection;

    /** Table des entrées du coffre. */
    private TableView<Entree> tableEntrees;

    /** Valeur « site » du panneau de détail. */
    private Label detailSite;

    /** Valeur « identifiant » du panneau de détail. */
    private Label detailIdentifiant;

    /** Valeur « mot de passe » (masquée) du panneau de détail. */
    private Label detailMotDePasse;

    /** Valeur « catégorie » du panneau de détail. */
    private Label detailCategorie;

    /** Valeur « expire le » du panneau de détail, colorée si la date approche. */
    private Label detailExpiration;

    /** Panneau de droite qui affiche l'entrée sélectionnée. */
    private VBox panneauDetail;

    /** Minuteur qui vide le presse-papiers après {@link #DELAI_PRESSE_PAPIERS}. */
    private PauseTransition minuteurPressePapiers;

    /** Dernier mot de passe copié, pour ne vider le presse-papiers que s'il le contient encore. */
    private String dernierMotDePasseCopie;

    /** Horloge qui décompte une seconde à chaque tic pour le verrouillage automatique. */
    private Timeline horlogeVerrouillage;

    /** Secondes restantes avant le verrouillage automatique. */
    private int secondesAvantVerrouillage;

    /** Compte à rebours affiché dans la barre d'état. */
    private Label mentionVerrouillage;

    /**
     * Construit l'écran principal : en-tête, barre latérale, table,
     * panneau de détail et barre d'état.
     */
    public EcranPrincipal(Coffre coffre) {

        this.coffre = coffre;
        // POUR LE TOP
        // Icône : un cadenas blanc dans un carré noir arrondi //
        SVGPath dessinCadenas = new SVGPath();
        dessinCadenas.setContent("M7 10V7a5 5 0 0 1 10 0v3h1a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2h1zm2 0h6V7a3 3 0 0 0-6 0v3z");
        dessinCadenas.getStyleClass().add("icone-dessin");

        StackPane fondIcone = new StackPane();
        fondIcone.getChildren().add(dessinCadenas);
        fondIcone.setPrefSize(28, 28);
        fondIcone.setMaxSize(28, 28);
        fondIcone.getStyleClass().add("icone-fond");

        // Textes
        Label titre = new Label("Coffre");
        titre.getStyleClass().add("gras");

        Label nomFichier = new Label(CheminsCoffre.NOM_COFFRE + ".db");
        nomFichier.getStyleClass().add("texte-secondaire");

        Button boutonNouvelle = new Button("Nouvelle entrée");
        boutonNouvelle.getStyleClass().add("bouton-principal");

        Region espaceHaut = new Region();
        HBox.setHgrow(espaceHaut, Priority.ALWAYS);

        Button boutonExpirations = new Button("Expirations");
        boutonExpirations.getStyleClass().add("bouton-secondaire");
        boutonExpirations.setOnAction(e -> afficherExpirations());

        HBox enTete = new HBox(10, fondIcone, titre, nomFichier, espaceHaut, boutonExpirations, boutonNouvelle);
        enTete.setAlignment(Pos.CENTER_LEFT);
        enTete.setPrefHeight(56);
        enTete.setPadding(new Insets(0, 16, 0, 16));
        enTete.getStyleClass().add("en-tete");
        setTop(enTete);

        // LA BARRE LATERALE
        listeCategories = new VBox(6);
        gestionnaireCategories = new GestionnaireCategories(Categories.PAR_DEFAUT);

        Button boutonCategories = new Button("Gérer les catégories");
        boutonCategories.setMaxWidth(Double.MAX_VALUE);
        boutonCategories.getStyleClass().add("bouton-secondaire");
        boutonCategories.setOnAction(e -> gererCategories());

        Region espaceLateral = new Region();
        VBox.setVgrow(espaceLateral, Priority.ALWAYS);

        Button boutonVerrouiller = new Button("Verrouiller");
        boutonVerrouiller.setMaxWidth(Double.MAX_VALUE);
        boutonVerrouiller.getStyleClass().add("bouton-secondaire");

        VBox barreLaterale = new VBox(listeCategories, espaceLateral, boutonCategories, boutonVerrouiller);
        barreLaterale.setSpacing(6);
        barreLaterale.setPadding(new Insets(16));
        barreLaterale.setPrefWidth(LARGEUR_BARRE_LATERALE);
        barreLaterale.setMinWidth(170);
        barreLaterale.setMinHeight(100);
        barreLaterale.getStyleClass().add("barre-laterale");

        

        //ZONE CENTRALE
        entrees = FXCollections.observableArrayList();
        entreesFiltrees = new FilteredList<>(entrees);

        // La SortedList garde le tri par clic sur les en-têtes malgré le filtre
        SortedList<Entree> entreesTriees = new SortedList<>(entreesFiltrees);
        tableEntrees = new TableView<>(entreesTriees);
        entreesTriees.comparatorProperty().bind(tableEntrees.comparatorProperty());

        // COLONNES
        TableColumn<Entree, String> colonneSite = new TableColumn<>("Site");
        colonneSite.setCellValueFactory(new PropertyValueFactory<>("site"));

        TableColumn<Entree, String> colonneIdentifiant = new TableColumn<>("Identifiant");
        colonneIdentifiant.setCellValueFactory(new PropertyValueFactory<>("identifiant"));

        // Le mot de passe n'est jamais affiché en clair dans la table
        TableColumn<Entree, String> colonneMotDePasse = new TableColumn<>("Mot de passe");
        colonneMotDePasse.setCellValueFactory(new PropertyValueFactory<>("motDePasse"));
        colonneMotDePasse.setSortable(false);
        colonneMotDePasse.setCellFactory(colonne -> new TableCell<>() {
            {
                getStyleClass().add("masque");
            }

            /**
             * Affiche des points à la place du mot de passe.
             *
             * @param motDePasse le mot de passe de la ligne
             * @param vide       true si la ligne est vide
             */
            @Override
            protected void updateItem(String motDePasse, boolean vide) {
                super.updateItem(motDePasse, vide);
                setText(vide || motDePasse == null ? null : MASQUE);
            }
        });

        TableColumn<Entree, String> colonneCategorie = new TableColumn<>("Catégorie");
        colonneCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));

        // La cellule reçoit l'entrée entière pour pouvoir colorer la date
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
        colonneExpiration.setComparator(Comparator.comparing(Entree::getDateExpiration,
                Comparator.nullsLast(Comparator.naturalOrder())));

        tableEntrees.getColumns().add(colonneSite);
        tableEntrees.getColumns().add(colonneIdentifiant);
        tableEntrees.getColumns().add(colonneMotDePasse);
        tableEntrees.getColumns().add(colonneCategorie);
        tableEntrees.getColumns().add(colonneExpiration);

        // Largeurs minimales : en petite fenêtre, la table défile plutôt que de tronquer
        colonneSite.setMinWidth(100);
        colonneIdentifiant.setMinWidth(90);
        colonneMotDePasse.setMinWidth(95);
        colonneCategorie.setMinWidth(85);
        colonneExpiration.setMinWidth(95);
        tableEntrees.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        // On regarde la largeur de l'écran entier et non celle de la table
        // la table s'élargit quand une colonne apparaît, ce qui ferait boucler
        widthProperty().addListener((obs, ancienne, largeur) ->
                colonneCategorie.setVisible(largeur.doubleValue() >= LARGEUR_FENETRE_SANS_CATEGORIE));

        try {
            entrees.setAll(coffre.lister());
            // récupère les catégories créées lors des sessions précédentes
            for (Entree entree : entrees) {
                String categorie = entree.getCategorie();
                if (!categorie.isBlank() && !gestionnaireCategories.contient(categorie)) {
                    gestionnaireCategories.ajouter(categorie);
                }
            }
            mettreAJourCategories();
        } catch (Exception e) {
            tableEntrees.setPlaceholder(new Label("Impossible de lire le coffre."));
        }

        // La barre latérale se redessine à chaque ajout, modification ou suppression
        entrees.addListener((ListChangeListener<Entree>) changement -> mettreAJourCategories());

        VBox.setVgrow(tableEntrees, Priority.ALWAYS);

        tableEntrees.setPlaceholder(new Label("Aucune entrée dans ce coffre."));

        titreSection = new Label();
        titreSection.getStyleClass().add("titre-section");

        VBox zoneCentrale = new VBox(titreSection, tableEntrees);
        zoneCentrale.setSpacing(12);
        zoneCentrale.setPadding(new Insets(16));
        zoneCentrale.setMinWidth(300);


        //PANNEAU DE DETAIL
        Label titreDetail = new Label("Détail");
        titreDetail.getStyleClass().add("titre-detail");

        // LES LIBELLES
        Label libelleSite = new Label("Site");
        libelleSite.getStyleClass().add("libelle");
        Label libelleIdentifiant = new Label("Identifiant");
        libelleIdentifiant.getStyleClass().add("libelle");
        Label libelleMotDePasse = new Label("Mot de passe");
        libelleMotDePasse.getStyleClass().add("libelle");
        Label libelleCategorie = new Label("Catégorie");
        libelleCategorie.getStyleClass().add("libelle");
        Label libelleExpiration = new Label("Expire le");
        libelleExpiration.getStyleClass().add("libelle");

        // LES VALEURS
        detailSite = new Label();
        detailSite.getStyleClass().add("valeur");
        detailIdentifiant = new Label();
        detailIdentifiant.getStyleClass().add("valeur");
        detailMotDePasse = new Label();
        detailMotDePasse.getStyleClass().addAll("valeur", "masque");
        detailCategorie = new Label();
        detailCategorie.getStyleClass().add("valeur");
        detailExpiration = new Label();
        detailExpiration.getStyleClass().add("valeur");

        // LES 3 BOUTONS
        Button boutonCopier = new Button("Copier le mot de passe");
        boutonCopier.getStyleClass().add("bouton-principal");
        boutonCopier.setMaxWidth(Double.MAX_VALUE);
        boutonCopier.disableProperty().bind(tableEntrees.getSelectionModel().selectedItemProperty().isNull());
        

        minuteurPressePapiers = new PauseTransition(DELAI_PRESSE_PAPIERS);
        minuteurPressePapiers.setOnFinished(e -> effacerPressePapiers());

        Button boutonModifier = new Button("Modifier");
        boutonModifier.getStyleClass().add("bouton-secondaire");
        boutonModifier.disableProperty().bind(tableEntrees.getSelectionModel().selectedItemProperty().isNull());
        

        Button boutonSupprimer = new Button("Supprimer");
        boutonSupprimer.getStyleClass().add("bouton-danger");
        boutonSupprimer.disableProperty().bind(tableEntrees.getSelectionModel().selectedItemProperty().isNull());
        

        boutonNouvelle.setOnAction(e -> nouvelleEntree());
        boutonCopier.setOnAction(e -> copierMotDePasse());
        boutonModifier.setOnAction(e -> modifierEntree());
        boutonSupprimer.setOnAction(e -> supprimerEntree());
        boutonVerrouiller.setOnAction(e -> verrouiller());

        HBox ligneBoutons = new HBox(boutonModifier, boutonSupprimer);
        ligneBoutons.setSpacing(8);
        // Les deux boutons se partagent la largeur du panneau
        boutonModifier.setMaxWidth(Double.MAX_VALUE);
        boutonSupprimer.setMaxWidth(Double.MAX_VALUE);
        boutonModifier.setMinWidth(Region.USE_PREF_SIZE);
        boutonSupprimer.setMinWidth(Region.USE_PREF_SIZE);
        HBox.setHgrow(boutonModifier, Priority.ALWAYS);
        HBox.setHgrow(boutonSupprimer, Priority.ALWAYS);


        panneauDetail = new VBox();
        panneauDetail.getChildren().addAll(titreDetail, 
            libelleSite, detailSite, 
            libelleIdentifiant, detailIdentifiant,
            libelleMotDePasse, detailMotDePasse,
            libelleCategorie, detailCategorie,
            libelleExpiration, detailExpiration,
            boutonCopier, ligneBoutons
        );
        panneauDetail.setSpacing(6);
        panneauDetail.setPadding(new Insets(16));
        panneauDetail.setPrefWidth(LARGEUR_PANNEAU_DETAIL);
        panneauDetail.setMinWidth(230);
        panneauDetail.setPrefHeight(300);
        panneauDetail.setMinHeight(220);
        panneauDetail.getStyleClass().add("panneau-detail");

        tableEntrees.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> afficherDetail(nouveau));

        // Un double-clic sur une ligne ouvre la modification
        tableEntrees.setRowFactory(table -> {
            TableRow<Entree> ligne = new TableRow<>();
            ligne.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !ligne.isEmpty()) {
                    modifierEntree();
                }
            });
            return ligne;
        });

        //LE SPLITPANE
        SplitPane separateur = new SplitPane();
        separateur.getItems().addAll(barreLaterale, zoneCentrale, panneauDetail);
        // Quand la fenêtre change de taille, seule la zone centrale s'adapte :
        // la barre latérale et le panneau de détail gardent leur largeur
        SplitPane.setResizableWithParent(barreLaterale, false);
        SplitPane.setResizableWithParent(panneauDetail, false);
        separateur.widthProperty().addListener(new ChangeListener<>() {
            /**
             * Place les séparateurs une seule fois, quand la fenêtre a reçu sa largeur.
             *
             * @param obs      la largeur observée
             * @param ancienne l'ancienne largeur
             * @param largeur  la nouvelle largeur
             */
            @Override
            public void changed(ObservableValue<? extends Number> obs,
                                Number ancienne, Number largeur) {
                // Place les séparateurs une seule fois, à la première mise en page
                if (largeur.doubleValue() > 0) {
                    separateur.setDividerPositions(
                            LARGEUR_BARRE_LATERALE / largeur.doubleValue(),
                            1 - LARGEUR_PANNEAU_DETAIL / largeur.doubleValue());
                    separateur.widthProperty().removeListener(this);
                }
            }
        });
        setCenter(separateur);


        //BARRE DETAT
        Label mentionChiffrement = new Label("Chiffré (AES-256-GCM)");
        Region espaceBas = new Region();
        mentionVerrouillage = new Label();

        HBox barreEtat = new HBox(mentionChiffrement, espaceBas, mentionVerrouillage);
        barreEtat.setAlignment(Pos.CENTER_LEFT); 
        barreEtat.setPrefHeight(36);
        HBox.setHgrow(espaceBas, Priority.ALWAYS);
        barreEtat.setPadding(new Insets(0, 16, 0, 16));
    
        barreEtat.getStyleClass().add("barre-etat");

        setBottom(barreEtat);

        afficherCategorie(null);
        demarrerVerrouillageAutomatique();
    }

    /**
     * Lance le compte à rebours du verrouillage automatique. Toute action
     * de l'utilisateur dans l'écran (souris, clavier) le remet à zéro.
     */
    private void demarrerVerrouillageAutomatique() {
        horlogeVerrouillage = new Timeline(new KeyFrame(Duration.seconds(1), e -> decompterUneSeconde()));
        horlogeVerrouillage.setCycleCount(Animation.INDEFINITE);

        addEventFilter(InputEvent.ANY, e -> relancerVerrouillageAutomatique());

        relancerVerrouillageAutomatique();
        horlogeVerrouillage.play();
    }

    /**
     * Remet le compte à rebours du verrouillage automatique à sa valeur de départ.
     */
    private void relancerVerrouillageAutomatique() {
        secondesAvantVerrouillage = DELAI_VERROUILLAGE_SECONDES;
        afficherCompteARebours();
    }

    /**
     * Retire une seconde au compte à rebours et verrouille le coffre à zéro.
     * Si une boîte de dialogue est ouverte, on attend qu'elle soit fermée.
     */
    private void decompterUneSeconde() {
        secondesAvantVerrouillage--;
        if (secondesAvantVerrouillage > 0) {
            afficherCompteARebours();
        } else if (Window.getWindows().size() > 1) {
            relancerVerrouillageAutomatique();
        } else {
            verrouiller();
        }
    }

    /**
     * Affiche le temps restant avant verrouillage au format m:ss.
     */
    private void afficherCompteARebours() {
        int minutes = secondesAvantVerrouillage / 60;
        int secondes = secondesAvantVerrouillage % 60;
        mentionVerrouillage.setText(String.format("Verrouillage automatique dans %d:%02d", minutes, secondes));
    }

    /**
     * Redessine la liste des catégories de la barre latérale, avec le
     * nombre d'entrées de chacune (même les catégories encore vides).
     * Si la catégorie affichée n'existe plus, revient à « Toutes les entrées ».
     */
    private void mettreAJourCategories() {
        Map<String, Integer> decompte = Categories.compter(entrees);
        int sansCategorie = entrees.size() - decompte.values().stream().mapToInt(Integer::intValue).sum();

        boolean existeEncore = categorieAffichee == null
                || gestionnaireCategories.getCategories().contains(categorieAffichee)
                || (categorieAffichee.isEmpty() && sansCategorie > 0);
        if (!existeEncore) {
            afficherCategorie(null);
            return;
        }

        listeCategories.getChildren().clear();
        listeCategories.getChildren().add(nouvelleLigneCategorie("Toutes les entrées", null, entrees.size()));

        Label rubrique = new Label("Catégories");
        rubrique.getStyleClass().add("titre-rubrique");
        listeCategories.getChildren().add(rubrique);

        for (String categorie : gestionnaireCategories.getCategories()) {
            listeCategories.getChildren().add(
                    nouvelleLigneCategorie(categorie, categorie, decompte.getOrDefault(categorie, 0)));
        }
        if (sansCategorie > 0) {
            listeCategories.getChildren().add(nouvelleLigneCategorie("Sans catégorie", "", sansCategorie));
        }
    }

    /**
     * Ouvre le dialogue de gestion des catégories, puis redessine la barre latérale.
     */
    private void gererCategories() {
        List<Entree> avant = new ArrayList<>(entrees);
        DialogueCategories dialogue = new DialogueCategories(gestionnaireCategories, entrees);
        dialogue.showAndWait();

        // renommer ou supprimer une catégorie remplace les entrées concernées dans la liste : on les enregistre
        for (Entree entree : entrees) {
            if (!avant.contains(entree)) {
                try {
                    coffre.modifier(entree);
                } catch (Exception e) {
                    Alert alerte = new Alert(Alert.AlertType.ERROR);
                    alerte.setHeaderText("Enregistrement impossible");
                    alerte.setContentText("Les catégories n'ont pas pu être enregistrées dans le coffre.");
                    alerte.getDialogPane().getStylesheets()
                            .add(getClass().getResource("/fr/sesame/css/style.css").toExternalForm());
                    alerte.showAndWait();
                    break;
                }
            }
        }
        mettreAJourCategories();
    }

    /**
     * Crée une ligne cliquable de la barre latérale.
     *
     * @param texte     le texte affiché
     * @param categorie la catégorie à afficher au clic, ou {@code null} pour toutes
     * @param nombre    le nombre d'entrées, affiché à droite
     * @return la ligne
     */
    private Label nouvelleLigneCategorie(String texte, String categorie, int nombre) {
        Label nombreEntrees = new Label(String.valueOf(nombre));
        nombreEntrees.getStyleClass().add("nombre");

        Label ligne = new Label(texte, nombreEntrees);
        ligne.setContentDisplay(ContentDisplay.RIGHT);
        ligne.setGraphicTextGap(8);
        ligne.setMaxWidth(Double.MAX_VALUE);
        if (Objects.equals(categorie, categorieAffichee)) {
            ligne.getStyleClass().add(STYLE_ACTIF);
        }
        ligne.setOnMouseClicked(e -> afficherCategorie(categorie));
        return ligne;
    }

    /**
     * N'affiche dans la table que les entrées d'une catégorie.
     *
     * @param categorie la catégorie, ou {@code null} pour toutes les entrées
     */
    private void afficherCategorie(String categorie) {
        categorieAffichee = categorie;
        if (categorie == null) {
            entreesFiltrees.setPredicate(null);
            titreSection.setText("Toutes les entrées");
        } else {
            entreesFiltrees.setPredicate(entree -> categorie.equals(entree.getCategorie()));
            titreSection.setText(categorie.isEmpty() ? "Sans catégorie" : categorie);
        }
        mettreAJourCategories();
    }

    /**
     * Sélectionne une entrée dans la table, en revenant à « Toutes les entrées »
     * si elle n'appartient pas à la catégorie affichée.
     *
     * @param entree l'entrée à sélectionner
     */
    private void selectionner(Entree entree) {
        if (!entreesFiltrees.contains(entree)) {
            afficherCategorie(null);
        }
        tableEntrees.getSelectionModel().select(entree);
    }


    /**
     * Remplit le panneau de détail avec l'entrée sélectionnée.
     *
     * @param entree l'entrée à afficher, ou {@code null} pour vider le panneau
     */
    private void afficherDetail(Entree entree) {
        if (entree == null) {
            detailSite.setText("");
            detailIdentifiant.setText("");
            detailMotDePasse.setText("");
            detailCategorie.setText("");
        } else {
            detailSite.setText(entree.getSite());
            detailIdentifiant.setText(entree.getIdentifiant());
            detailMotDePasse.setText(MASQUE);
            detailCategorie.setText(entree.getCategorie().isBlank() ? "Aucune" : entree.getCategorie());
        }
        AffichageExpiration.afficher(detailExpiration, entree, LocalDate.now());
    }

    /**
     * Ouvre le dialogue de saisie et ajoute l'entrée saisie à la table.
     */
    private void nouvelleEntree() {
        DialogueEntree dialogue = new DialogueEntree(gestionnaireCategories.getCategories());
        Optional<Entree> resultat = dialogue.showAndWait();

        if (resultat.isPresent()) {
            try {
                Entree enregistree = coffre.ajouter(resultat.get());  // la base attribue l'id
                entrees.add(enregistree);       // on affiche l'objet renvoyé, pas celui du dialogue
                selectionner(enregistree);
            } catch (Exception e) {
                Alert alerte = new Alert(Alert.AlertType.ERROR);
                alerte.setHeaderText("Enregistrement impossible");
                alerte.setContentText("L'entrée n'a pas pu être enregistrée dans le coffre.");
                alerte.getDialogPane().getStylesheets()
                        .add(getClass().getResource("/fr/sesame/css/style.css").toExternalForm());
                alerte.showAndWait();
            }
        }
    }

    /**
     * Ouvre le dialogue de modification de l'entrée sélectionnée
     * et remplace l'entrée dans la table si l'utilisateur valide.
     */
    private void modifierEntree() {
        Entree entreeSelectionnee = tableEntrees.getSelectionModel().getSelectedItem();
        if (entreeSelectionnee == null) {
            return;
        }
        DialogueEntree dialogue = new DialogueEntree(entreeSelectionnee, gestionnaireCategories.getCategories());
        Optional<Entree> resultat = dialogue.showAndWait();
        if (resultat.isPresent()) {
            Entree entreeModifiee = resultat.get();
            try {
                coffre.modifier(entreeModifiee);
                int position = entrees.indexOf(entreeSelectionnee);
                entrees.set(position, entreeModifiee);
                selectionner(entreeModifiee);
            } catch (Exception e) {
                Alert alerte = new Alert(Alert.AlertType.ERROR);
                alerte.setHeaderText("Modification impossible");
                alerte.setContentText("L'entrée n'a pas pu être modifiée dans le coffre.");
                alerte.getDialogPane().getStylesheets()
                        .add(getClass().getResource("/fr/sesame/css/style.css").toExternalForm());
                alerte.showAndWait();
            }
        }
    }

    /**
     * Ouvre le dialogue qui liste les mots de passe expirant avant une période donnée.
     */
    private void afficherExpirations() {
        DialogueExpirations dialogue = new DialogueExpirations(entrees);
        dialogue.showAndWait();
    }

    /**
     * Copie le mot de passe de l'entrée sélectionnée dans le presse-papiers
     * et lance le minuteur qui l'effacera après {@link #DELAI_PRESSE_PAPIERS}.
     */
    private void copierMotDePasse() {
        Entree entreeSelectionnee = tableEntrees.getSelectionModel().getSelectedItem();
        if (entreeSelectionnee == null) {
            return;
        }

        Clipboard pressePapiers = Clipboard.getSystemClipboard();
        ClipboardContent contenu = new ClipboardContent();

        contenu.putString(entreeSelectionnee.getMotDePasse());
        pressePapiers.setContent(contenu);

        dernierMotDePasseCopie = entreeSelectionnee.getMotDePasse();
        minuteurPressePapiers.playFromStart();
    }

    /**
     * Vide le presse-papiers, mais seulement s'il contient encore le mot de passe
     * copié par Sésame : on ne touche pas à ce que l'utilisateur a copié depuis.
     */
    private void effacerPressePapiers() {
        Clipboard pressePapiers = Clipboard.getSystemClipboard();

        String mdp = pressePapiers.getString();

        if (dernierMotDePasseCopie != null && dernierMotDePasseCopie.equals(mdp)) {
            pressePapiers.clear();
        }
        dernierMotDePasseCopie = null;
    }

    /**
     * Supprime l'entrée sélectionnée, après confirmation de l'utilisateur.
     */
    private void supprimerEntree() {
        Entree entreeSelectionnee = tableEntrees.getSelectionModel().getSelectedItem();
        if (entreeSelectionnee == null) {
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Supprimer une entrée");
        confirmation.setHeaderText("Supprimer " + entreeSelectionnee.getSite() + " ?");
        confirmation.setContentText("L'entrée et son mot de passe seront retirés du coffre.");
        confirmation.getDialogPane().getStylesheets()
                .add(getClass().getResource("/fr/sesame/css/style.css").toExternalForm());
        Optional<ButtonType> reponse = confirmation.showAndWait();
        if (reponse.isPresent() && reponse.get() == ButtonType.OK) {
            try {
                coffre.supprimer(entreeSelectionnee.getId());
                entrees.remove(entreeSelectionnee);
            } catch (Exception e) {
                Alert alerte = new Alert(Alert.AlertType.ERROR);
                alerte.setHeaderText("Suppression impossible");
                alerte.setContentText("L'entrée n'a pas pu être supprimée du coffre.");
                alerte.getDialogPane().getStylesheets()
                        .add(getClass().getResource("/fr/sesame/css/style.css").toExternalForm());
                alerte.showAndWait();
            }
        }
    }

    /**
     * Verrouille le coffre : vide le presse-papiers, arrête les minuteurs
     * et revient à l'écran de connexion.
     */
    private void verrouiller() {
        effacerPressePapiers();
        minuteurPressePapiers.stop();
        horlogeVerrouillage.stop();
        fermerCoffre();

        EcranConnexion ecranConnexion = new EcranConnexion();
        getScene().setRoot(ecranConnexion);
        ecranConnexion.donnerLeFocus();
    }

    /**
     * Ferme le coffre. À appeler au verrouillage et à la fermeture de la fenêtre.
     */
    public void fermerCoffre() {
        try {
            coffre.close();
        } catch (SQLException e) {
            // on quitte cet écran de toute façon, il n'y a rien à rattraper
        }
    }

}