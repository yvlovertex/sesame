package fr.sesame.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * Recherche des mots de passe dont la validité expire avant une date donnée.
 *
 * Cette recherche ne dépend pas de l'interface graphique : elle peut être
 * utilisée par n'importe quel écran et testée seule.
 *
 * @author Julyan KLEIN
 */
public final class RechercheExpiration {

    /**
     * Classe utilitaire : pas d'instance.
     */
    private RechercheExpiration() {
    }

    /**
     * Renvoie les entrées qui expirent avant une date limite,
     * de la plus ancienne date d'expiration à la plus récente.
     * Les entrées sans date d'expiration ne sont jamais retenues.
     *
     * @param entrees les entrées parmi lesquelles chercher
     * @param limite  la date limite (exclue)
     * @return une nouvelle liste triée, éventuellement vide
     */
    public static List<Entree> expirantAvant(Collection<Entree> entrees, LocalDate limite) {
        List<Entree> resultat = new ArrayList<>();
        for (Entree entree : entrees) {
            if (entree.expireAvant(limite)) {
                resultat.add(entree);
            }
        }
        resultat.sort(Comparator.comparing(Entree::getDateExpiration));
        return resultat;
    }
}
