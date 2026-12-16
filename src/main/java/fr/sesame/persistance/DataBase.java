package fr.sesame.persistance;

import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.time.LocalDate;
import fr.sesame.model.Entree;
import fr.sesame.securite.Crypto;
import java.sql.Statement;

import java.nio.file.Path;

public class DataBase {

    // ===== Constantes =====
    private static final String DOSSIER = ".sesame";
    private static final String NOM_COFFRE = "coffre";

    private static final Pattern NOM_VALIDE = Pattern.compile("[A-Za-z0-9_-]{1,50}");

    // Texte témoin chiffré à la création du coffre. Son déchiffrement à l'ouverture
    // prouve que le mot de passe maître est le bon, sans avoir à stocker ce mot de passe.
    private static final String TEMOIN = "test";

    private static final String SQL_INFOS_COFFRE = """
            CREATE TABLE IF NOT EXISTS infos_coffre (
                id          INTEGER PRIMARY KEY CHECK (id = 1),
                nom         TEXT    NOT NULL,
                sel         BLOB    NOT NULL,
                iterations  INTEGER NOT NULL,
                temoin      TEXT    NOT NULL,
                cree_le     TEXT    NOT NULL
            )
            """;

    private static final String SQL_ENTREE = """
            CREATE TABLE IF NOT EXISTS entree (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                site         TEXT NOT NULL,
                identifiant  TEXT NOT NULL DEFAULT '',
                mdp_chiffre  TEXT NOT NULL,
                categorie    TEXT NOT NULL DEFAULT '',
                date_expiration TEXT
            )
            """;

    private static final String SQL_INDEX_SITE =
            "CREATE INDEX IF NOT EXISTS idx_entree_site ON entree(site)";           // un index permet de retrouver une valeur sans parcourir toute la table, utile pour les colonnes sur lesquelles on filtre souvent

    private static final String SQL_INDEX_CATEGORIE =
            "CREATE INDEX IF NOT EXISTS idx_entree_categorie ON entree(categorie)";

    // ===== Attributs =====
    private final Connection conn;
    private final Crypto crypto;

    private DataBase(Connection conn, Crypto crypto) {
        this.conn = conn;
        this.crypto = crypto;
    }

    // ===== Privées =====

    private static Path cheminCoffre() throws IOException {     // c'est le seul endroit où le programme sait où vit le fichier
        verifierNom();  // le nom est une constante, donc ce test ne peut échouer que si on la modifie
        Path dossier = Path.of(System.getProperty("user.home"), DOSSIER);
        Files.createDirectories(dossier);
        return dossier.resolve(NOM_COFFRE + ".db"); // construit le nom du fichier : coffre.db
    }


    private static Connection conx() throws SQLException, IOException {  // seul endroit qui sait comment on parle à SQLite, avec le préfixe jdbc:sqlite: . Les autres méthodes demandent juste une connexion
        String url = "jdbc:sqlite:" + cheminCoffre();
        return DriverManager.getConnection(url);
    }

    private static void verifierNom() { // vérifie que le nom ne contient que des caractères autorisés, pour qu'il ne puisse pas faire sortir le fichier du dossier .sesame
        if (NOM_COFFRE == null || !NOM_VALIDE.matcher(NOM_COFFRE).matches()) {
            throw new IllegalArgumentException("Nom de coffre invalide : " + NOM_COFFRE);
        }
    }

    private static void creerTables(Connection conn) throws SQLException {     // la définition des tables
        Statement stmt = conn.createStatement();
        // crée les tables à l'aide des constantes SQL déclarées en haut
        // je les ai séparées de la méthode par souci de propreté et de lisibilité
        stmt.execute(SQL_INFOS_COFFRE);
        stmt.execute(SQL_ENTREE);
        stmt.execute(SQL_INDEX_SITE);
        stmt.execute(SQL_INDEX_CATEGORIE);
    }

    private Entree lireEntree(ResultSet rs) throws Exception {   // traduit une ligne du résultat SQL en objet Entree
        String texteDate = rs.getString("date_expiration"); // sqlite n'a pas de type date, donc date_expiration contient du texte
        LocalDate expiration = (texteDate == null) ? null : LocalDate.parse(texteDate); // on ne peut pas convertir directement, car LocalDate.parse(null) lève une exception

        return new Entree(              // construction de l'objet avec les colonnes de la ligne courante
                rs.getInt("id"),
                rs.getString("site"),
                rs.getString("identifiant"),
                crypto.decrypt(rs.getString("mdp_chiffre")),    // la base ne contient que le mot de passe chiffré
                rs.getString("categorie"),
                expiration);
    }

    // ===== Le coffre =====

    /**
     * Indique si le coffre existe déjà sur le disque.
     *
     * @return true si le fichier du coffre est présent
     * @throws IOException si le dossier des coffres n'est pas accessible
     */
    public static boolean existe() throws IOException {
        return Files.exists(cheminCoffre());
    }

    /**
     * Crée un coffre vide : le fichier, les tables, le sel et le témoin chiffré.
     *
     * @param mdp le mot de passe maître choisi par l'utilisateur
     * @throws Exception si le fichier ou le chiffrement échoue
     */
    public static void creer(String mdp) throws Exception {
        byte[] sel = Crypto.generateSalt();
        Crypto crypto = new Crypto(mdp, sel);

        try (Connection conn = conx()) {    // try-with-resources : ferme la connexion automatiquement à la sortie du bloc
            creerTables(conn);

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO infos_coffre (id, nom, sel, iterations, temoin, cree_le)"
                    + " VALUES (1, ?, ?, ?, ?, ?)");
            ps.setString(1, NOM_COFFRE);
            ps.setBytes(2, sel);
            ps.setInt(3, 600_000);  // nombre d'itérations où PBKDF2 répète son calcul pour transformer le mot de passe maître en clé AES
            ps.setString(4, crypto.encrypt(TEMOIN));   // on range le témoin chiffré, il servira à vérifier le mot de passe à l'ouverture
            ps.setString(5, LocalDate.now().toString());
            ps.executeUpdate();
        }
    }

    /**
     * Déverrouille le coffre après vérification du mot de passe maître.
     *
     * @param mdp le mot de passe maître saisi
     * @return le coffre ouvert, à fermer avec close()
     * @throws Exception si le mot de passe est faux ou le coffre illisible
     */
    public static DataBase ouvrir(String mdp) throws Exception {    // déverrouille le coffre à chaque lancement
        Connection conn = conx();

        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT sel, temoin FROM infos_coffre WHERE id = 1");
        rs.next();
        byte[] sel = rs.getBytes("sel");
        String temoinChiffre = rs.getString("temoin");

        Crypto crypto = new Crypto(mdp, sel); // dérive la clé à partir du mot de passe saisi et du sel lu en base
        try {
            String s = crypto.decrypt(temoinChiffre);
            if (!s.equals(TEMOIN)) {    // si le déchiffrement ne redonne pas le témoin, la clé n'est pas la bonne
                throw new Exception("Témoin incorrect");
            }
        } catch (Exception e) {
            conn.close();
            throw new Exception("Mot de passe maître incorrect");
        }

        return new DataBase(conn, crypto);
    }

    /**
     * Ferme la connexion au coffre.
     *
     * @throws SQLException si la fermeture échoue
     */
    public void close() throws SQLException {
        conn.close();
    }

    /**
     * Renvoie toutes les entrées du coffre, mot de passe déchiffré, triées par site.
     *
     * @return la liste des entrées, éventuellement vide
     * @throws Exception si la lecture ou le déchiffrement échoue
     */
    public List<Entree> lister() throws Exception {     // fait la liste de toutes les entrées
        List<Entree> entrees = new ArrayList<>();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM entree ORDER BY site");
        while (rs.next()) { // next() avance d'une ligne et renvoie false quand il n'y en a plus
            entrees.add(lireEntree(rs));
        }
        return entrees;
    }

    /**
     * Enregistre une nouvelle entrée.
     *
     * @param e l'entrée à enregistrer, sans identifiant technique
     * @return la même entrée, avec l'identifiant attribué par la base
     * @throws Exception si l'insertion ou le chiffrement échoue
     */
    // à savoir : l'id de l'entrée n'est pas donné en avance, il est attribué par la base dans cette méthode
    public Entree ajouter(Entree e) throws Exception {  // ajoute une entrée
        PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO entree (site, identifiant, mdp_chiffre, categorie, date_expiration)"   // toutes les informations qu'on a besoin de renseigner dans une entrée
                + " VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS); // demande au driver de garder l'id que SQLite va générer
        remplir(ps, e);     // l'INSERT et l'UPDATE ont les mêmes cinq champs, d'où la méthode commune
        // donc on remplit, et ensuite on exécute
        ps.executeUpdate();     // executeUpdate sert aux INSERT, UPDATE et DELETE ; il renvoie le nombre de lignes touchées, dont on n'a pas besoin ici

        ResultSet cles = ps.getGeneratedKeys();
        cles.next();    // le curseur démarre avant la première ligne, il faut avancer dessus pour pouvoir lire
        return new Entree(cles.getInt(1), e.getSite(), e.getIdentifiant(),
                e.getMotDePasse(), e.getCategorie(), e.getDateExpiration()); // renvoie l'entrée avec l'id qui vient d'être créé
    }

    /**
     * Met à jour une entrée déjà enregistrée.
     *
     * @param e l'entrée modifiée, avec son identifiant technique
     * @throws Exception si la mise à jour ou le chiffrement échoue
     */
    public void modifier(Entree e) throws Exception {
        PreparedStatement ps = conn.prepareStatement(
                "UPDATE entree SET site = ?, identifiant = ?, mdp_chiffre = ?,"
                + " categorie = ?, date_expiration = ? WHERE id = ?");
        remplir(ps, e);
        ps.setInt(6, e.getId());
        ps.executeUpdate();
    }

    /**
     * Supprime une entrée.
     *
     * @param id l'identifiant technique de l'entrée
     * @throws SQLException si la suppression échoue
     */
    public void supprimer(int id) throws SQLException {
        PreparedStatement ps = conn.prepareStatement("DELETE FROM entree WHERE id = ?");
        ps.setInt(1, id);
        ps.executeUpdate();
    }

    private void remplir(PreparedStatement ps, Entree e) throws Exception { // évite de répéter le chiffrement et la conversion de date entre ajouter et modifier
        LocalDate date = e.getDateExpiration();
        ps.setString(1, e.getSite());
        ps.setString(2, e.getIdentifiant());
        ps.setString(3, crypto.encrypt(e.getMotDePasse()));
        ps.setString(4, e.getCategorie());
        ps.setString(5, (date == null) ? null : date.toString());
    }
}
