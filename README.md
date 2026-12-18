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

## Coffre de test fourni

Le dépôt contient un coffre déjà prêt : `data/coffre.db`.
**Mot de passe maître : `test`**

Lancer l'application depuis la racine du projet suffit pour l'ouvrir.
Pour repartir d'un coffre vide (écran de création), supprimer le dossier
`data/` : l'application demandera alors de choisir un mot de passe maître.

## Commandes

À lancer dans PowerShell, à la racine du projet (JDK 21 requis) :

| Commande | Effet |
|---|---|
| `.\mvnw javafx:run` | lance l'application |
| `.\mvnw test` | lance les tests JUnit |
| `.\mvnw package` | crée le JAR exécutable `target\sesame.jar` |
| `java -jar target\sesame.jar` | lance le JAR (depuis la racine du projet, voir « Base de données ») |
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

## Base de données

Le coffre est un fichier **SQLite** unique : `data/coffre.db`, créé dans le
dossier d'où l'application est lancée (la racine du projet). Aucun serveur
n'est nécessaire. L'accès se fait en JDBC avec des `PreparedStatement`, qui
séparent le SQL des valeurs (pas d'injection SQL).

### Tables

| Table | Contenu |
|---|---|
| `infos_coffre` | une seule ligne : nom, **sel** (16 octets), nombre d'itérations PBKDF2, **témoin** chiffré, date de création |
| `entree` | une ligne par entrée : `site`, `identifiant`, `mdp_chiffre`, `categorie`, `date_expiration` |

Deux index (`site` et `categorie`) accélèrent la recherche et le filtrage.
Seul le mot de passe de chaque entrée est chiffré ; le site, l'identifiant
et la catégorie restent lisibles pour permettre le tri et la recherche.

### Le mot de passe maître

Il n'est **jamais stocké**, ni en clair ni chiffré. Il sert uniquement à
fabriquer la clé AES :

1. À la création, un sel aléatoire est tiré, puis PBKDF2-HMAC-SHA256
   (600 000 itérations) transforme mot de passe maître + sel en clé AES-256.
2. Le texte « test » est chiffré avec cette clé : c'est le **témoin**.
   Le sel et le témoin sont rangés dans `infos_coffre`.
3. À l'ouverture, la clé est recalculée avec le mot de passe saisi, puis le
   témoin est déchiffré. S'il redonne « test », le mot de passe est bon ;
   sinon l'erreur « Mot de passe maître incorrect » est levée.

Chaque mot de passe d'entrée est chiffré en AES-256-GCM avec un IV aléatoire
de 12 octets, donc deux chiffrements du même texte sont différents.

### Organisation du code de stockage

| Classe | Rôle |
|---|---|
| `CheminsCoffre` | où se trouve le fichier (`data/coffre.db`) et s'il existe |
| `ConnexionCoffre` | ouverture de la connexion SQLite |
| `Schema` | création des tables et des index |
| `Coffre` | création, ouverture, lecture, ajout, modification et suppression, avec chiffrement via `Crypto` |

`Coffre` est la seule classe que l'interface appelle ; elle ne connaît pas le SQL.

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
`EntreeTest`, `RechercheExpirationTest`, `CategoriesTest`,
`GestionnaireCategoriesTest`, `CryptoTest` et `CoffreTest`. Les tests
liés aux dates utilisent une date du jour fixe.

`CoffreTest` travaille sur un vrai fichier SQLite placé dans un dossier
temporaire, supprimé à la fin : le coffre `data/coffre.db` n'est jamais touché.
`VerificationCrypto` et `VerificationCoffre` sont deux petits programmes à
lancer à la main, qui affichent leurs résultats.
