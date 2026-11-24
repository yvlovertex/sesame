package fr.sesame;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.SplitPane;

/**
 * Fenêtre principale : liste des entrées du coffre..
 * @author Julyan KLEIN
 */

public class EcranPrincipal extends BorderPane {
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

        HBox hbox = new HBox(10, fondIcone, titre, coffreVault);
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setPrefHeight(56);
        hbox.setPadding(new Insets(0, 16, 0, 16));
        hbox.getStyleClass().add("en-tete");
        setTop(hbox);


        // LA BARRE LATERALE
        Label entree = new Label("Toutes les entrées");
        Label entreeTest1 = new Label("Web");
        Label entreeTest2 = new Label("Important");


        Region placeRestanteLaterale = new Region();
        VBox.setVgrow(placeRestanteLaterale, Priority.ALWAYS);

        Button Verrouiller = new Button();
        Verrouiller.setMaxWidth(Double.MAX_VALUE);

        VBox vbox = new VBox(entree, entreeTest1, entreeTest2, placeRestanteLaterale, Verrouiller);
        vbox.setSpacing(6);
        vbox.setPadding(new Insets(16));
        vbox.setPrefWidth(250);
        vbox.setMinHeight(100);
        vbox.getStyleClass().add("barre-laterale");


        //ZONE CENTRALE
        Label tableEntree = new Label("Table des entrées");

        VBox vboxEntree = new VBox(tableEntree);
        vboxEntree.setPadding(new Insets(16));
        vboxEntree.setMinWidth(360);


        //PANNEAU DE DETAIL
        Label detailEntree = new Label("provisoire");
        VBox vboxDetail = new VBox(detailEntree);
        vboxDetail.setPadding(new Insets(16));
        vboxDetail.setPrefHeight(300);
        vboxDetail.setMinHeight(220);
        

        //LE SPLITPANE
        SplitPane splitPaneCenter = new SplitPane(getItems().addAll(barreLaterale, zoneCentrale, panneauDetail));
        splitPaneCenter.setDividerPositions(0.2, 0.75);
        splitPaneCenter.setResizableWithParent(barreLaterale, false);
        setCenter(splitPaneCenter);


        //BARRE DETAT
        Label chiffre = new Label("Chiffré (AES-256-GCM)");
        Region regionBot = new Region();
        Label verrouillage = new Label("verrouillage automatique dans 5:00");

        HBox hboxBot = new HBox(chiffre, regionBot, verrouillage);
        hboxBot.setAlignment(Pos.CENTER_LEFT); 
        hboxBot.setPrefHeight(36);
        hboxBot.setPadding(new Insets(0, 16, 0, 16))
    
        hboxBot.getStyleClass().add("barre-etat");

        setBottom(hboxBot);
    }


    

}