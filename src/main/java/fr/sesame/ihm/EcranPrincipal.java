package fr.sesame.ihm;

import java.util.Optional;

import fr.sesame.model.Entree;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.Clipboard;
import javafx.animation.PauseTransition;
import javafx.util.Duration;


/**
 * Fenêtre principale : liste des entrées du coffre..
 * @author Julyan KLEIN
 */

public class EcranPrincipal extends BorderPane {
    private TableView<Entree> tableEntree;
    private Label detailSite;
    private Label detailIdentifiant;
    private Label detailMotDePasse;
    private Label detailCategorie;
    private VBox panneauDetail;

    private PauseTransition minuteurPressePapiers;
    private String dernierMotDePassseCopie;

    public EcranPrincipal() {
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

        Label coffreVault = new Label("coffre.vault");
        coffreVault.getStyleClass().add("texte-secondaire");

        Button boutonNouvelle = new Button("nouveau mdp");
        boutonNouvelle.getStyleClass().add("bouton-principal");

        Region regionTop = new Region();
        HBox.setHgrow(regionTop, Priority.ALWAYS);

        HBox hbox = new HBox(10, fondIcone, titre, coffreVault, regionTop, boutonNouvelle);
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setPrefHeight(56);
        hbox.setPadding(new Insets(0, 16, 0, 16));
        hbox.getStyleClass().add("en-tete");
        setTop(hbox);

        // LA BARRE LATERALE
        Label entree = new Label("Toutes les entrées");
        entree.getStyleClass().add("actif");

        Label entreeTest1 = new Label("Web");
        Label entreeTest2 = new Label("Important");

        Region placeRestanteLaterale = new Region();
        VBox.setVgrow(placeRestanteLaterale, Priority.ALWAYS);

        Button btnVerrouiller = new Button("Verrouiller");
        btnVerrouiller.setMaxWidth(Double.MAX_VALUE);
        btnVerrouiller.getStyleClass().add("bouton-secondaire");

        VBox barreLaterale = new VBox(entree, entreeTest1, entreeTest2, placeRestanteLaterale, btnVerrouiller);
        barreLaterale.setSpacing(6);
        barreLaterale.setPadding(new Insets(16));
        barreLaterale.setPrefWidth(250);
        barreLaterale.setMinHeight(100);
        barreLaterale.getStyleClass().add("barre-laterale");

        

        //ZONE CENTRALE
        tableEntree = new TableView<>();

        // COLONNES
        TableColumn<Entree, String> siteColumn = new TableColumn<>("Site");
        siteColumn.setCellValueFactory(new PropertyValueFactory<>("site"));

        TableColumn<Entree, String> idColumn = new TableColumn<>("Identifiant");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("identifiant"));

        TableColumn<Entree, String> mdpColumn = new TableColumn<>("Mot de passe");
        mdpColumn.setCellValueFactory(new PropertyValueFactory<>("motDePasse"));

        TableColumn<Entree, String> categorieColumn = new TableColumn<>("Catégorie");
        categorieColumn.setCellValueFactory(new PropertyValueFactory<>("categorie"));

        tableEntree.getColumns().add(siteColumn);
        tableEntree.getColumns().add(idColumn);
        tableEntree.getColumns().add(mdpColumn);
        tableEntree.getColumns().add(categorieColumn);

        tableEntree.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Entrées de démonstration, le temps que la partie données soit prête
        tableEntree.getItems().add(new Entree("github.com", "julyan", "motdepasse", "Web"));
        tableEntree.getItems().add(new Entree("ametice.univ-amu.fr", "jklein", "motdepasse", "École"));
        tableEntree.getItems().add(new Entree("leboncoin.fr", "yvlovertex", "motdepasse", "Important"));

        VBox.setVgrow(tableEntree, Priority.ALWAYS);

        tableEntree.setPlaceholder(new Label("Aucune entrée dans ce coffre."));

        Label titreSection = new Label("Toutes les entrées");
        titreSection.getStyleClass().add("titre-section");

        VBox zoneCentrale = new VBox(titreSection, tableEntree);
        zoneCentrale.setSpacing(12);
        zoneCentrale.setPadding(new Insets(16));
        zoneCentrale.setMinWidth(360);


        //PANNEAU DE DETAIL
        Label detailTexte = new Label("détail");
        detailTexte.getStyleClass().add("titre-detail");

        // LES 4 LIBELLES
        Label siteText = new Label("Site");
        siteText.getStyleClass().add("libelle");
        Label identifiantText = new Label("Identifiant");
        identifiantText.getStyleClass().add("libelle");
        Label mdpText = new Label("Mot de passe");
        mdpText.getStyleClass().add("libelle");
        Label categorieText = new Label("Catégorie");
        categorieText.getStyleClass().add("libelle");

        // LES 4 VALEURS
        detailSite = new Label();
        detailSite.getStyleClass().add("valeur");
        detailIdentifiant = new Label();
        detailIdentifiant.getStyleClass().add("valeur");
        detailMotDePasse = new Label();
        detailMotDePasse.getStyleClass().addAll("valeur", "masque");
        detailCategorie = new Label();
        detailCategorie.getStyleClass().add("valeur");

        // LES 3 BOUTONS
        Button boutonCopier = new Button("Copier le mot de passe");
        boutonCopier.getStyleClass().add("bouton-principal");
        boutonCopier.disableProperty().bind(tableEntree.getSelectionModel().selectedItemProperty().isNull());
        

        minuteurPressePapiers = new PauseTransition(Duration.seconds(15));
        minuteurPressePapiers.setOnFinished(e -> effacerPressePapiers());

        Button boutonModifier = new Button("Modifier");
        boutonModifier.getStyleClass().add("bouton-secondaire");
        boutonModifier.setDisable(true);
        

        Button boutonSupprimer = new Button("Supprimer");
        boutonSupprimer.getStyleClass().add("bouton-danger");
        boutonSupprimer.disableProperty().bind(tableEntree.getSelectionModel().selectedItemProperty().isNull());
        

        boutonNouvelle.setOnAction(e -> nouvelleEntree());
        boutonCopier.setOnAction(e -> copierMotDePasse());
        boutonSupprimer.setOnAction(e -> supprimerEntree());
        btnVerrouiller.setOnAction(e -> verrouiller());

        HBox ligne = new HBox(boutonModifier, boutonSupprimer);
        ligne.setSpacing(8);
        HBox.setHgrow(boutonModifier, Priority.ALWAYS);
        HBox.setHgrow(boutonSupprimer, Priority.ALWAYS);


        panneauDetail = new VBox();
        panneauDetail.getChildren().addAll(detailTexte, 
            siteText, detailSite, 
            identifiantText, detailIdentifiant,
            mdpText, detailMotDePasse,
            categorieText, detailCategorie,
            boutonCopier, ligne
        );
        panneauDetail.setSpacing(6);
        panneauDetail.setPadding(new Insets(16));
        panneauDetail.setPrefHeight(300);
        panneauDetail.setMinHeight(220);
        panneauDetail.getStyleClass().add("panneau-detail");

        tableEntree.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> affichage(nouveau));

        //LE SPLITPANE
        SplitPane splitPaneCenter = new SplitPane();
        splitPaneCenter.getItems().addAll(barreLaterale, zoneCentrale, panneauDetail);
        splitPaneCenter.setDividerPositions(0.2, 0.75);
        SplitPane.setResizableWithParent(barreLaterale, false);
        setCenter(splitPaneCenter);


        //BARRE DETAT
        Label chiffre = new Label("Chiffré (AES-256-GCM)");
        Region regionBot = new Region();
        Label verrouillage = new Label("verrouillage automatique dans 5:00");

        HBox hboxBot = new HBox(chiffre, regionBot, verrouillage);
        hboxBot.setAlignment(Pos.CENTER_LEFT); 
        hboxBot.setPrefHeight(36);
        HBox.setHgrow(regionBot, Priority.ALWAYS);
        hboxBot.setPadding(new Insets(0, 16, 0, 16));
    
        hboxBot.getStyleClass().add("barre-etat");

        setBottom(hboxBot);
    }


    private void affichage(Entree entree) {
        if (entree == null) {
            detailSite.setText("");
            detailIdentifiant.setText("");
            detailMotDePasse.setText("");
            detailCategorie.setText("");
        } else {
            detailSite.setText(entree.getSite());
            detailIdentifiant.setText(entree.getIdentifiant());
            detailMotDePasse.setText("**********");
            detailCategorie.setText(entree.getCategorie());
        }
        
    }

    /**
     * Ouvre le dialogue de saisie et ajoute l'entrée saisie à la table.
     */
    private void nouvelleEntree() {
        DialogueEntree dialogue = new DialogueEntree();
        Optional<Entree> resultat = dialogue.showAndWait();
        resultat.ifPresent(entree -> {
            tableEntree.getItems().add(entree);
            tableEntree.getSelectionModel().select(entree);
        });
    }

    private void copierMotDePasse() {
        Entree myEntree = tableEntree.getSelectionModel().getSelectedItem();
        if (myEntree == null) {
            return;
        }

        Clipboard clipboardSystem = Clipboard.getSystemClipboard();
        ClipboardContent clipboard = new ClipboardContent();

        clipboard.putString(myEntree.getMotDePasse());
        clipboardSystem.setContent(clipboard);

        dernierMotDePassseCopie = myEntree.getMotDePasse();
        minuteurPressePapiers.playFromStart();
    }
    
    private void effacerPressePapiers() {
        Clipboard clipboardSystem = Clipboard.getSystemClipboard();

        String mdp = clipboardSystem.getString();

        if (dernierMotDePassseCopie != null && dernierMotDePassseCopie.equals(mdp)) {
            clipboardSystem.clear();
        }
        dernierMotDePassseCopie = null;
    }


    private void supprimerEntree() {
        Entree myEntree = tableEntree.getSelectionModel().getSelectedItem();
        if (myEntree == null) {
            return;
        }
        Alert alerteEntreeConf = new Alert(Alert.AlertType.CONFIRMATION);
        alerteEntreeConf.setTitle("Supprimer une entrée");
        alerteEntreeConf.setHeaderText("Supprimer " + myEntree.getSite() + " ?");
        alerteEntreeConf.setContentText("L'opération est définitive");
        Optional<ButtonType> reponse = alerteEntreeConf.showAndWait();
        if (reponse.isPresent() && reponse.get() == ButtonType.OK) {
            tableEntree.getItems().remove(myEntree);
        }
    }

    private void verrouiller() {
        effacerPressePapiers();
        minuteurPressePapiers.stop();

        EcranConnexion verrouillageEcran = new EcranConnexion();
        getScene().setRoot(verrouillageEcran);
        verrouillageEcran.donnerLeFocus();
    }
}