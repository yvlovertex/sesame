<div align="center">

# Sésame

**Un gestionnaire de mots de passe de bureau, en Java et JavaFX.**<br>
Tous les mots de passe dans un seul coffre chiffré, ouvert par un seul mot de passe maître.

[![Java 21](https://img.shields.io/badge/Java-21-E76F00?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![JavaFX 21](https://img.shields.io/badge/JavaFX-21.0.5-1F6FEB?style=flat-square)](https://openjfx.io/)
[![SQLite](https://img.shields.io/badge/SQLite-JDBC%203.46-003B57?style=flat-square&logo=sqlite&logoColor=white)](https://github.com/xerial/sqlite-jdbc)
[![Maven](https://img.shields.io/badge/Maven-wrapper%203.9.11-C71A36?style=flat-square&logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![JUnit 5](https://img.shields.io/badge/JUnit-5.11-25A162?style=flat-square&logo=junit5&logoColor=white)](https://junit.org/junit5/)
<br>
![AES-256-GCM](https://img.shields.io/badge/chiffrement-AES--256--GCM-18181B?style=flat-square)
![PBKDF2](https://img.shields.io/badge/d%C3%A9rivation-PBKDF2--HMAC--SHA256%20%C2%B7%20600%20000%20it%C3%A9rations-18181B?style=flat-square)
![Tests](https://img.shields.io/badge/tests%20JUnit-46-18181B?style=flat-square)

<br>

<img src="docs/captures/01-coffre.webp" alt="Écran principal : catégories à gauche, table des entrées au centre, détail de l'entrée choisie à droite" width="100%">

<sub>Écran principal, sur un coffre de démonstration aux données fictives.</sub>

</div>

---

## Sommaire

- [Aperçu](#aperçu)
- [Fonctionnalités](#fonctionnalités)
- [Sécurité et cryptographie](#sécurité-et-cryptographie)
- [Architecture](#architecture)
- [Base de données](#base-de-données)
- [Installation et lancement](#installation-et-lancement)
- [Tests](#tests)
- [Structure du dépôt](#structure-du-dépôt)
- [Auteurs](#auteurs)

---

## Aperçu

<table>
  <tr>
    <td width="50%" valign="top">
      <img src="docs/captures/04-connexion.webp" alt="Écran de déverrouillage du coffre">
      <p align="center"><b>Déverrouillage</b><br><sub>Mot de passe maître, trois essais au plus.</sub></p>
    </td>
    <td width="50%" valign="top">
      <img src="docs/captures/02-generateur.webp" alt="Dialogue d'ajout d'une entrée avec le générateur de mots de passe">
      <p align="center"><b>Ajout d'une entrée et générateur</b><br><sub>Longueur, jeux de caractères, jauge d'entropie.</sub></p>
    </td>
  </tr>
  <tr>
    <td colspan="2" valign="top" align="center">
      <img src="docs/captures/03-expirations.webp" alt="Dialogue des mots de passe qui expirent bientôt" width="60%">
      <p align="center"><b>Expirations</b><br><sub>Les mots de passe qui expirent avant une période ou une date choisie.</sub></p>
    </td>
  </tr>
</table>

> [!NOTE]
> Les captures montrent un coffre de démonstration : tous les sites et identifiants sont fictifs (domaines en `example`).

---

## Fonctionnalités

<table>
<tr><td width="50%" valign="top">

#### Le coffre
- **Création** au premier lancement : mot de passe maître saisi deux fois.
- **Déverrouillage** par le mot de passe maître ; après **3 essais incorrects** d'affilée, l'application se ferme.
- Chaque entrée garde : **site** ou machine, **identifiant**, **mot de passe**, **catégorie**, **date d'expiration** (ou « Jamais »).
- **Ajout**, **modification** (bouton ou double-clic sur une ligne) et **suppression** (avec confirmation).
- Table triable par clic sur les en-têtes ; la colonne Catégorie se cache quand la fenêtre fait moins de 1 050 px de large.

</td><td width="50%" valign="top">

#### Catégories
- Filtre dans la barre latérale, avec le nombre d'entrées de chacune (« Toutes les entrées », puis chaque catégorie, puis « Sans catégorie » s'il y a lieu).
- Catégories proposées d'office : Web, Serveurs, École, Banque, Perso.
- **Gestion** (ajout, renommage, suppression) : 30 caractères au plus, pas de doublon (casse ignorée). Renommer met à jour les entrées concernées ; supprimer les laisse « sans catégorie ».

</td></tr>
<tr><td valign="top">

#### Générateur de mots de passe
- Longueur de **8 à 64** caractères (20 par défaut).
- Jeux cochables : majuscules, minuscules, chiffres, symboles `!@#$%^&*()-_=+[]{}`.
- Option « Exclure 0, O, l, 1 » (caractères ambigus).
- Tirage avec `SecureRandom`.
- **Jauge de robustesse** en bits d'entropie : `longueur × log2(taille de l'alphabet)`.

| Entropie | Verdict |
|---|---|
| moins de 50 bits | Faible |
| 50 à 69 | Moyen |
| 70 à 99 | Bon |
| 100 et plus | Excellent |

</td><td valign="top">

#### Expirations
- Nouvelle entrée : expiration proposée **un an** plus tard, modifiable ou « Jamais ».
- Dates colorées dans la table : <b>rouge</b> si dépassée, <b>orange</b> à moins de 30 jours.
- Dialogue « Expirations » : mots de passe qui expirent dans moins de **7 jours, 1 mois, 3 mois, 1 an**, ou avant une date précise, du plus urgent au plus lointain.

#### Protection à l'écran
- Mots de passe **masqués** (`••••••••`) dans la table et dans le panneau de détail.
- **Copie** dans le presse-papiers, **effacée au bout de 15 s** (seulement si le presse-papiers contient encore ce mot de passe).
- **Verrouillage** manuel, et **automatique après 5 min** d'inactivité, avec le compte à rebours affiché en bas de la fenêtre.

</td></tr>
</table>

---

## Sécurité et cryptographie

Tout le chiffrement est dans une seule classe, [`Crypto`](src/main/java/fr/sesame/securite/Crypto.java), qui s'appuie uniquement sur la JCA du JDK (`javax.crypto`), sans bibliothèque externe.

| Élément | Valeur dans le code |
|---|---|
| Dérivation de clé | `PBKDF2WithHmacSHA256`, **600 000** itérations |
| Sel | 16 octets, `SecureRandom`, un par coffre |
| Clé | AES **256 bits** |
| Chiffrement | `AES/GCM/NoPadding` (chiffrement authentifié) |
| Vecteur d'initialisation | 12 octets, `SecureRandom`, **nouveau à chaque chiffrement** |
| Tag d'authentification | 128 bits |
| Format stocké | Base64( IV ‖ chiffré ‖ tag ) |

### Le mot de passe maître n'est jamais enregistré

Ni en clair, ni haché, ni chiffré. Il sert seulement à recalculer la clé AES. Pour savoir s'il est juste, le coffre garde un **témoin** : un petit texte connu, chiffré avec la clé à la création.

```mermaid
sequenceDiagram
    autonumber
    actor U as Utilisateur
    participant E as EcranConnexion
    participant C as Coffre
    participant K as Crypto
    participant DB as coffre.db

    U->>E: mot de passe maître
    E->>C: ouvrir(mdp)
    C->>DB: SELECT sel, temoin FROM infos_coffre
    DB-->>C: sel, témoin chiffré
    C->>K: new Crypto(mdp, sel)
    Note over K: PBKDF2-HMAC-SHA256<br/>600 000 itérations → clé AES-256
    C->>K: decrypt(témoin)
    alt clé juste : tag GCM valide et témoin retrouvé
        K-->>C: témoin en clair
        C-->>E: coffre ouvert
        E->>E: EcranPrincipal(coffre)
    else mauvaise clé : tag GCM refusé
        K--xC: exception
        C-->>E: « Mot de passe maître incorrect »
        E->>U: essais restants (fermeture au 3e échec)
    end
```

### Ce qui est chiffré, ce qui ne l'est pas

| Colonne | Stockage |
|---|---|
| `mdp_chiffre` | **chiffré** (AES-256-GCM, IV propre à chaque valeur) |
| `site`, `identifiant`, `categorie`, `date_expiration` | en clair, pour le tri par site et le filtrage par catégorie |

Comme l'IV est tiré à chaque chiffrement, deux mots de passe identiques donnent deux valeurs chiffrées différentes (vérifié par un test). Et comme GCM authentifie les données, une valeur modifiée dans la base est refusée au déchiffrement au lieu de redonner un texte faux.

### Autres protections dans le code

- **Requêtes préparées** (`PreparedStatement`) pour toute valeur venue de l'utilisateur : pas d'injection SQL.
- `PBEKeySpec.clearPassword()` efface la copie du mot de passe gardée par la dérivation, dès la clé calculée.
- Le nom du fichier du coffre est vérifié par une liste blanche (`[A-Za-z0-9_-]{1,50}`) : il ne peut pas sortir du dossier `data/`.
- Au verrouillage : presse-papiers vidé, minuteurs arrêtés, **connexion à la base fermée**, retour à l'écran de connexion. La connexion est aussi fermée à la fermeture de la fenêtre.

---

## Architecture

Le code est rangé par responsabilité. L'interface ne touche ni au SQL ni au chiffrement : elle passe par **`Coffre`**, la seule classe qui parle à la base et à `Crypto` (de la persistance, l'interface ne demande à `CheminsCoffre` que le nom du fichier et s'il existe déjà).

```mermaid
flowchart TB
    subgraph demarrage["fr.sesame · démarrage"]
        Lanceur --> App
    end

    subgraph ihm["fr.sesame.ihm · interface JavaFX"]
        EcranConnexion
        EcranPrincipal
        DialogueEntree
        DialogueExpirations
        DialogueCategories
        AffichageExpiration
    end

    subgraph service["fr.sesame.service"]
        Coffre
    end

    subgraph securite["fr.sesame.securite"]
        Crypto
    end

    subgraph persistance["fr.sesame.persistance"]
        CheminsCoffre
        ConnexionCoffre
        Schema
    end

    subgraph model["fr.sesame.model · sans JavaFX"]
        Entree
        RechercheExpiration
        Categories
        GestionnaireCategories
    end

    subgraph generateur["fr.sesame.generateur"]
        Generateur
        JeuDeCaracteres{{"«interface» JeuDeCaracteres"}}
        Majuscules & Minuscules & Chiffres & Symboles -. implémente .-> JeuDeCaracteres
        Generateur --> JeuDeCaracteres
    end

    App --> EcranConnexion
    EcranConnexion -- "creer / ouvrir" --> Coffre
    EcranConnexion -- "coffre ouvert" --> EcranPrincipal
    EcranPrincipal -- "lister / ajouter / modifier / supprimer" --> Coffre
    EcranPrincipal --> DialogueEntree & DialogueExpirations & DialogueCategories
    EcranPrincipal --> Categories & GestionnaireCategories
    DialogueEntree --> Generateur
    DialogueExpirations --> RechercheExpiration
    DialogueCategories --> GestionnaireCategories
    EcranPrincipal & DialogueExpirations --> AffichageExpiration

    Coffre --> Crypto
    Coffre --> ConnexionCoffre --> CheminsCoffre
    Coffre --> Schema
    Coffre --> Entree

    classDef cle fill:#18181b,color:#fff,stroke:#18181b
    class Coffre,Crypto cle
```

| Paquet | Rôle |
|---|---|
| `fr.sesame` | démarrage : `App` (l'application JavaFX) et `Lanceur`, point d'entrée du JAR |
| `fr.sesame.ihm` | écrans et boîtes de dialogue JavaFX, mis en forme par une feuille de style unique ([`style.css`](src/main/resources/fr/sesame/css/style.css)) |
| `fr.sesame.service` | `Coffre` : création, ouverture, lecture, ajout, modification, suppression, chiffrement via `Crypto` |
| `fr.sesame.securite` | `Crypto` : dérivation de clé, chiffrement, déchiffrement |
| `fr.sesame.persistance` | emplacement du fichier, connexion JDBC, création des tables |
| `fr.sesame.model` | `Entree` (immuable) et traitements testables sans fenêtre : expirations, décompte et gestion des catégories |
| `fr.sesame.generateur` | générateur de mots de passe et jeux de caractères |

### Patrons de conception

**Stratégie** (`fr.sesame.generateur`) : `Generateur` reçoit une liste de `JeuDeCaracteres` et ne connaît aucune classe concrète. Ajouter un jeu (lettres accentuées, par exemple) revient à écrire une classe de plus, sans toucher au générateur. Le dialogue de saisie choisit les stratégies selon les cases cochées.

**Observateur** (JavaFX) : la table affiche une `SortedList` sur une `FilteredList` d'une `ObservableList`. Un ajout ou une suppression met à jour la table et les compteurs de la barre latérale ; le panneau de détail écoute la sélection ; le dialogue des expirations écoute la date choisie.

---

## Base de données

Le coffre est un fichier **SQLite** unique, `data/coffre.db`, créé dans le dossier d'où l'application est lancée. Aucun serveur n'est nécessaire ; l'accès se fait en JDBC (`org.xerial:sqlite-jdbc`). Tables et index sont définis dans [`Schema`](src/main/java/fr/sesame/persistance/Schema.java).

```mermaid
erDiagram
    infos_coffre {
        INTEGER id PK "toujours 1 : une seule ligne"
        TEXT nom
        BLOB sel "16 octets"
        INTEGER iterations "600 000"
        TEXT temoin "chiffré"
        TEXT cree_le
    }
    entree {
        INTEGER id PK "AUTOINCREMENT"
        TEXT site "indexé"
        TEXT identifiant
        TEXT mdp_chiffre "AES-256-GCM, Base64"
        TEXT categorie "indexé"
        TEXT date_expiration "AAAA-MM-JJ ou NULL"
    }
```

SQLite n'a pas de type date : l'expiration est rangée en texte ISO et relue en `LocalDate`.

---

## Installation et lancement

### Prérequis

- **JDK 21** (le projet compile avec `maven.compiler.release` 21).
- Rien d'autre : Maven est fourni par le wrapper (`mvnw`), et JavaFX comme le pilote SQLite sont téléchargés par Maven.

### Commandes

À lancer à la racine du projet.

| Windows (PowerShell) | Linux / macOS | Effet |
|---|---|---|
| `.\mvnw javafx:run` | `./mvnw javafx:run` | lance l'application |
| `.\mvnw test` | `./mvnw test` | lance les tests JUnit |
| `.\mvnw package` | `./mvnw package` | crée le JAR autonome `target/sesame.jar` (JavaFX inclus, via `maven-shade-plugin`) |
| `java -jar target\sesame.jar` | `java -jar target/sesame.jar` | lance le JAR, **depuis la racine du projet** (le coffre est cherché dans `data/` du dossier courant) |
| `.\mvnw javadoc:javadoc` | `./mvnw javadoc:javadoc` | génère la Javadoc dans `target/reports/apidocs` |

### Coffre de test fourni

Le dépôt contient un coffre prêt à l'emploi, `data/coffre.db`.

> [!TIP]
> Mot de passe maître du coffre de test : **`test`**.<br>
> Pour repartir de zéro (écran « Créer le coffre »), supprimer le dossier `data/` : l'application demandera un nouveau mot de passe maître.

---

## Tests

**46 tests JUnit 5** dans `src/test/java`, lancés par `mvnw test`.

| Classe de test | Ce qui est vérifié | Tests |
|---|---|---|
| `CryptoTest` | aller-retour chiffrement / déchiffrement, deux chiffrements du même texte différents, mauvais mot de passe refusé, même mot de passe + même sel = même clé, sels différents | 5 |
| `CoffreTest` | création du fichier, coffre neuf vide, mauvais mot de passe refusé, ajout puis relecture, données conservées après fermeture, modification, suppression | 7 |
| `GenerateurTest` | longueur, jeux respectés, caractères ambigus exclus, cas vides, calcul de l'entropie | 9 |
| `EntreeTest` | accesseurs, entrée pas encore enregistrée, expiration (valable le jour même, jamais sans date, limite exclue) | 7 |
| `RechercheExpirationTest` | sélection avant la limite, tri du plus urgent au moins urgent, entrées sans date ignorées, liste vide | 4 |
| `CategoriesTest` | décompte par catégorie, entrées sans catégorie ignorées, ordre alphabétique français, catégories par défaut | 4 |
| `GestionnaireCategoriesTest` | tri, doublons et noms vides, ajout, renommage (entrées mises à jour), suppression, décompte | 10 |

`CoffreTest` travaille sur un vrai fichier SQLite dans un dossier temporaire (`@TempDir`) : le coffre `data/coffre.db` n'est jamais touché. Les tests liés aux dates utilisent une date du jour fixe.

`VerificationCrypto` et `VerificationCoffre` sont deux petits programmes à lancer à la main, qui affichent leurs résultats dans la console.

---

## Structure du dépôt

```text
sesame/
├── pom.xml                         dépendances et plugins Maven
├── mvnw, mvnw.cmd, .mvn/           wrapper Maven
├── data/
│   └── coffre.db                   coffre de test (mot de passe maître : test)
├── docs/
│   └── captures/                   captures du README
└── src/
    ├── main/
    │   ├── java/fr/sesame/
    │   │   ├── App.java            application JavaFX
    │   │   ├── Lanceur.java        point d'entrée du JAR
    │   │   ├── generateur/         Generateur + caracteres/ (Stratégie)
    │   │   ├── ihm/                écrans et boîtes de dialogue
    │   │   ├── model/              Entree, expirations, catégories
    │   │   ├── persistance/        CheminsCoffre, ConnexionCoffre, Schema
    │   │   ├── securite/           Crypto
    │   │   └── service/            Coffre
    │   └── resources/fr/sesame/css/
    │       └── style.css           feuille de style unique
    └── test/java/fr/sesame/        tests JUnit et programmes de vérification
```

---

## Auteurs

Projet réalisé en binôme. La répartition ci-dessous suit les balises `@author` du code et l'historique git.

<table>
  <tr>
    <td width="50%" valign="top">
      <h4>Julyan KLEIN · <a href="https://github.com/yvlovertex">@yvlovertex</a></h4>
      Interface JavaFX et feuille de style, générateur de mots de passe et ses jeux de caractères, modèle (entrées, expirations, catégories), démarrage de l'application, tests du modèle et du générateur.
    </td>
    <td width="50%" valign="top">
      <h4>Pierre PUGET · <a href="https://github.com/Stratore">@Stratore</a></h4>
      Cryptographie (<code>Crypto</code>), stockage SQLite (<code>CheminsCoffre</code>, <code>ConnexionCoffre</code>, <code>Schema</code>), service <code>Coffre</code> et son branchement dans l'application, tests du chiffrement et du coffre.
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center">
      <sub><code>EcranConnexion</code> et <code>EcranPrincipal</code> sont coécrits.</sub>
    </td>
  </tr>
</table>

Le dépôt ne contient pas de fichier de licence.
