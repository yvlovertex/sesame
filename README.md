# Sésame

Gestionnaire de mots de passe en Java et JavaFX : tous les mots de passe
sont rangés dans un coffre protégé par un seul mot de passe maître.

## Fonctionnalités

- Déverrouillage par mot de passe maître ; l'application se ferme après
  trois essais incorrects.
- Pour chaque entrée : site ou machine, identifiant, mot de passe,
  catégorie et date d'expiration.
- Ajout, modification (bouton ou double-clic) et suppression d'entrées.
- Boîte de dialogue « Expirations » : liste des mots de passe qui
  expirent avant une période choisie (7 jours, 1 mois, 3 mois, 1 an ou
  une date précise).
- Dates d'expiration colorées : rouge si dépassée, orange à moins de 30 jours.
- Générateur de mots de passe (longueur, jeux de caractères, exclusion
  des caractères ambigus) avec jauge de robustesse en bits d'entropie.
- Filtre par catégorie dans la barre latérale, et gestion des catégories
  (ajout, renommage, suppression) : renommer une catégorie met à jour ses
  entrées, la supprimer les laisse « sans catégorie ».
- Mots de passe masqués à l'écran ; copie dans le presse-papiers effacée
  au bout de 15 secondes.
- Verrouillage manuel, et automatique après 5 minutes d'inactivité.
- Chiffrement AES-256-GCM, clé dérivée du mot de passe maître par
  PBKDF2-HMAC-SHA256 (classe `Crypto`).

## Commandes

À lancer dans PowerShell, à la racine du projet (JDK 21 requis) :

| Commande | Effet |
|---|---|
| `.\mvnw javafx:run` | lance l'application |
| `.\mvnw test` | lance les tests JUnit |
| `.\mvnw package` | crée le JAR exécutable `target\sesame.jar` |
| `java -jar target\sesame.jar` | lance le JAR |
| `.\mvnw javadoc:javadoc` | crée la Javadoc dans `target\reports\apidocs` |

## Organisation du code

| Paquet | Rôle |
|---|---|
| `fr.sesame` | démarrage (`App`, `Lanceur` pour le JAR) |
| `fr.sesame.ihm` | écrans et boîtes de dialogue JavaFX |
| `fr.sesame.model` | données (`Entree`) et traitements sans interface (`RechercheExpiration`, `Categories`, `GestionnaireCategories`) |
| `fr.sesame.generateur` | générateur de mots de passe et jeux de caractères |
| `fr.sesame.securite` | chiffrement et déchiffrement (`Crypto`) |
| `fr.sesame.persistance` | stockage du coffre dans un fichier |
| `fr.sesame.service` | lien entre l'interface et le stockage (`Coffre`) |

Le modèle ne dépend pas de JavaFX : la recherche des expirations et le
décompte des catégories sont testés sans ouvrir de fenêtre.

## Design patterns

**Stratégie** : `fr.sesame.generateur`. Le `Generateur` reçoit une liste
de `JeuDeCaracteres` (l'interface stratégie) et ne connaît aucune classe
concrète (`Majuscules`, `Minuscules`, `Chiffres`, `Symboles`). Ajouter un
jeu de caractères revient à écrire une nouvelle classe, sans modifier le
générateur. Le dialogue de saisie choisit les stratégies selon les cases
cochées.

**Observateur** : l'interface réagit aux changements de données au lieu
de les surveiller. La table affiche une `FilteredList` d'une
`ObservableList` : un ajout ou une suppression met à jour la table et
les compteurs de la barre latérale ; le panneau de détail écoute la
sélection de la table ; le dialogue des expirations écoute la date choisie.

## Tests

Les tests JUnit 5 sont dans `src/test/java` : `GenerateurTest`,
`EntreeTest`, `RechercheExpirationTest`, `CategoriesTest` et
`GestionnaireCategoriesTest`. Les tests
liés aux dates utilisent une date du jour fixe.
