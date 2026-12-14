package fr.sesame.ihm;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import fr.sesame.model.Entree;
import javafx.scene.control.Labeled;

/**
 * Regroupe la façon d'afficher une date d'expiration, pour que la table,
 * le panneau de détail et le dialogue des expirations la présentent
 * tous de la même manière.
 *
 * Une date dépassée est affichée en rouge (classe CSS {@code expire}),
 * une date proche en orange (classe CSS {@code bientot}).
 *
 * @author Julyan KLEIN
 */
public final class AffichageExpiration {

    /** Nombre de jours avant l'expiration à partir duquel on prévient l'utilisateur. */
    public static final int JOURS_AVANT_ALERTE = 30;

    /** Format des dates affichées, par exemple 14/12/2026. */
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Classe CSS d'un mot de passe expiré. */
    private static final String STYLE_EXPIRE = "expire";

    /** Classe CSS d'un mot de passe qui expire bientôt. */
    private static final String STYLE_BIENTOT = "bientot";

    /**
     * Classe utilitaire : pas d'instance.
     */
    private AffichageExpiration() {
    }

    /**
     * Met une date en forme pour l'affichage.
     *
     * @param date la date, ou {@code null}
     * @return la date au format jj/mm/aaaa, ou « Jamais » si elle est absente
     */
    public static String formater(LocalDate date) {
        if (date == null) {
            return "Jamais";
        }
        return date.format(FORMAT);
    }

    /**
     * Affiche la date d'expiration d'une entrée dans un composant texte
     * et le colore selon qu'elle est dépassée, proche ou lointaine.
     *
     * @param composant  le label ou la cellule à remplir
     * @param entree     l'entrée à afficher, ou {@code null} pour vider le composant
     * @param aujourdhui la date du jour
     */
    public static void afficher(Labeled composant, Entree entree, LocalDate aujourdhui) {
        composant.getStyleClass().removeAll(STYLE_EXPIRE, STYLE_BIENTOT);
        if (entree == null) {
            composant.setText("");
            return;
        }

        composant.setText(formater(entree.getDateExpiration()));
        if (entree.estExpiree(aujourdhui)) {
            composant.getStyleClass().add(STYLE_EXPIRE);
        } else if (entree.expireAvant(aujourdhui.plusDays(JOURS_AVANT_ALERTE))) {
            composant.getStyleClass().add(STYLE_BIENTOT);
        }
    }
}
