# Sésame : diagramme de classes

Architecture **prévue** du projet. Elle sert de référence commune aux deux parties ; on met ce fichier à jour quand le code s'en écarte.
Le diagramme s'affiche directement sur GitHub et dans VS Code (aperçu Markdown).

- 🟦 **Partie A** : données, sécurité, logique (modèle, crypto, DAO, session, services)
- 🟧 **Partie B** : interface (contrôleurs, vues FXML, presse-papier, verrouillage auto)
- ⬜ Commun : démarrage de l'application

```mermaid
classDiagram
    direction LR

    %% ===================== Démarrage =====================
    class Lanceur {
        +main(String[] args)$
    }
    class App {
        +TITRE: String$
        +start(Stage fenetre)
        +ressource(String chemin)$ URL
        +main(String[] args)$
    }
    Lanceur ..> App : lance

    %% ===================== Modèle =====================
    namespace model {
        class Coffre {
            -entrees: List~Entree~
            -afficherExpirationsAuDemarrage: boolean
            -minutesVerrouillageAuto: int
            +getEntrees() List~Entree~
            +ajouter(Entree e)
            +supprimer(Entree e)
        }
        class Entree {
            -id: UUID
            -nom: String
            -categorie: Categorie
            -machineOuUrl: String
            -nomUtilisateur: String
            -motDePasse: String
            -dateExpiration: LocalDate
            -notes: String
            -dateCreation: LocalDateTime
            -dateModification: LocalDateTime
            +getStatut() StatutExpiration
            +joursAvantExpiration() long
            +estExpiree() boolean
            +getInitiale() String
        }
        class Categorie {
            <<enumeration>>
            SERVEURS
            WEB
            ECOLE
            BANQUE
            AUTRE
        }
        class StatutExpiration {
            <<enumeration>>
            EXPIREE
            BIENTOT
            NORMALE
            JAMAIS
        }
    }
    Coffre "1" *-- "0..*" Entree : contient
    Entree --> Categorie
    Entree ..> StatutExpiration

    %% ===================== Crypto (Strategy) =====================
    namespace crypto {
        class ChiffrementStrategy {
            <<interface>>
            +chiffrer(byte[] clair, SecretKey cle) byte[]
            +dechiffrer(byte[] chiffre, SecretKey cle) byte[]
        }
        class AesGcmStrategy {
            -TAILLE_IV: int = 12$
            -TAILLE_TAG: int = 128$
            +chiffrer(byte[] clair, SecretKey cle) byte[]
            +dechiffrer(byte[] chiffre, SecretKey cle) byte[]
        }
        class DerivationCle {
            -ITERATIONS: int = 310000$
            -TAILLE_SEL: int = 16$
            +genererSel()$ byte[]
            +deriver(char[] motDePasse, byte[] sel)$ SecretKey
        }
        class MotDePasseIncorrectException
    }
    AesGcmStrategy ..|> ChiffrementStrategy
    AesGcmStrategy ..> MotDePasseIncorrectException : lève

    %% ===================== DAO =====================
    namespace dao {
        class CoffreDAO {
            -fichier: Path
            -strategie: ChiffrementStrategy
            +existe() boolean
            +creer(char[] motDePasse) Coffre
            +charger(char[] motDePasse) Coffre
            +sauvegarder(Coffre coffre)
        }
    }
    CoffreDAO o-- ChiffrementStrategy : stratégie
    CoffreDAO ..> DerivationCle
    CoffreDAO ..> Coffre : lit / écrit

    %% ===================== Services =====================
    namespace service {
        class Session {
            <<singleton>>
            -instance: Session$
            -coffre: Coffre
            -cle: SecretKey
            -dao: CoffreDAO
            -Session()
            +getInstance()$ Session
            +ouvrir(CoffreDAO dao, char[] motDePasse)
            +getCoffre() Coffre
            +sauvegarder()
            +verrouiller()
        }
        class GenerateurMotDePasse {
            -aleatoire: SecureRandom
            +generer(OptionsGeneration options) String
        }
        class OptionsGeneration {
            -longueur: int
            -majuscules: boolean
            -minuscules: boolean
            -chiffres: boolean
            -symboles: boolean
            -exclureAmbigus: boolean
        }
        class AnalyseurRobustesse {
            +evaluer(String motDePasse)$ Robustesse
        }
        class Robustesse {
            -bits: double
            -niveau: NiveauRobustesse
            +getBits() double
            +getNiveau() NiveauRobustesse
        }
        class NiveauRobustesse {
            <<enumeration>>
            FAIBLE
            MOYEN
            BON
            EXCELLENT
        }
        class AnalyseSecurite {
            +faibles(List~Entree~)$ List~Entree~
            +reutilises(List~Entree~)$ List~Entree~
            +expires(List~Entree~)$ List~Entree~
        }
        class PressePapier {
            -DELAI_EFFACEMENT_SECONDES: int = 15$
            +copier(String texte)
        }
        class VerrouillageAuto {
            -minuteur: Timeline
            +demarrer(Runnable actionVerrouillage)
            +signalerActivite()
            +arreter()
        }
    }
    Session --> CoffreDAO
    Session --> Coffre
    GenerateurMotDePasse ..> OptionsGeneration
    AnalyseurRobustesse ..> Robustesse : crée
    Robustesse --> NiveauRobustesse
    AnalyseSecurite ..> AnalyseurRobustesse

    %% ===================== Contrôleurs (MVC) =====================
    namespace controller {
        class DeverrouillageController {
            -essaisRestants: int
            -ESSAIS_MAX: int$
            -deverrouiller()
            -creerCoffre()
            -ouvrirAutreFichier()
        }
        class PrincipalController {
            -entrees: ObservableList~Entree~
            -entreesFiltrees: FilteredList~Entree~
            -initialize()
            -nouvelleEntree()
            -modifierEntree()
            -supprimerEntree()
            -afficherExpirations()
            -verrouiller()
        }
        class EntreeController {
            -entreeEditee: Entree
            -genererMotDePasse()
            -mettreAJourRobustesse()
            -enregistrer()
        }
        class ExpirationsController {
            -periodeJours: int
            -filtrer(int jours)
            -renouveler(Entree e)
        }
    }
    DeverrouillageController ..> Session : ouvre
    DeverrouillageController ..> CoffreDAO
    PrincipalController ..> Session
    PrincipalController ..> EntreeController : ouvre
    PrincipalController ..> ExpirationsController : ouvre
    PrincipalController ..> AnalyseSecurite
    PrincipalController ..> PressePapier
    PrincipalController ..> VerrouillageAuto
    EntreeController ..> GenerateurMotDePasse
    EntreeController ..> AnalyseurRobustesse
    ExpirationsController ..> Session

    %% ===================== Notes sur les patterns =====================
    note for ChiffrementStrategy "Strategy : l'algorithme de chiffrement\nest interchangeable sans toucher au DAO"
    note for Session "Singleton : une seule session\ndéverrouillée dans l'application"
    note for PrincipalController "Observer : ObservableList + propriétés JavaFX,\nla TableView se met à jour toute seule"

    %% ===================== Couleurs A / B =====================
    style Coffre fill:#dbeafe,stroke:#1d4ed8
    style Entree fill:#dbeafe,stroke:#1d4ed8
    style Categorie fill:#dbeafe,stroke:#1d4ed8
    style StatutExpiration fill:#dbeafe,stroke:#1d4ed8
    style ChiffrementStrategy fill:#dbeafe,stroke:#1d4ed8
    style AesGcmStrategy fill:#dbeafe,stroke:#1d4ed8
    style DerivationCle fill:#dbeafe,stroke:#1d4ed8
    style MotDePasseIncorrectException fill:#dbeafe,stroke:#1d4ed8
    style CoffreDAO fill:#dbeafe,stroke:#1d4ed8
    style Session fill:#dbeafe,stroke:#1d4ed8
    style GenerateurMotDePasse fill:#dbeafe,stroke:#1d4ed8
    style OptionsGeneration fill:#dbeafe,stroke:#1d4ed8
    style AnalyseurRobustesse fill:#dbeafe,stroke:#1d4ed8
    style Robustesse fill:#dbeafe,stroke:#1d4ed8
    style NiveauRobustesse fill:#dbeafe,stroke:#1d4ed8
    style AnalyseSecurite fill:#dbeafe,stroke:#1d4ed8
    style DeverrouillageController fill:#dbeafe,stroke:#1d4ed8

    style PrincipalController fill:#ffedd5,stroke:#c2410c
    style EntreeController fill:#ffedd5,stroke:#c2410c
    style ExpirationsController fill:#ffedd5,stroke:#c2410c
    style PressePapier fill:#ffedd5,stroke:#c2410c
    style VerrouillageAuto fill:#ffedd5,stroke:#c2410c

    style App fill:#f4f4f5,stroke:#52525b
    style Lanceur fill:#f4f4f5,stroke:#52525b
```

## Lecture rapide

| Couche | Rôle | Pattern |
|---|---|---|
| `model` | Les données, sans JavaFX, sérialisables | |
| `crypto` | Dérivation de la clé (PBKDF2) et chiffrement (AES-GCM) | **Strategy** (GoF, comportemental) |
| `dao` | Lecture et écriture du fichier chiffré | DAO (architecture) |
| `service` | Session, générateur, robustesse, sécurité, presse-papier, verrouillage | **Singleton** (GoF, création) |
| `controller` + `view/*.fxml` | Interface JavaFX | MVC (architecture) + **Observer** (GoF, comportemental) |

Les flèches pleines `-->` indiquent une association (un attribut), les pointillés `..>` une dépendance (une simple utilisation), `..|>` une implémentation d'interface, `*--` une composition et `o--` une agrégation.
