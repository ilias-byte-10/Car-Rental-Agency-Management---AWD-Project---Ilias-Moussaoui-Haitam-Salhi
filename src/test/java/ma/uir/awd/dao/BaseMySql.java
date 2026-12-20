package ma.uir.awd.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Accès MySQL pour les tests d'intégration. Identifiants : root sans mot de passe par défaut,
 * surchargeables par -Ddb.user=… -Ddb.password=… (mvn test -Ddb.password=secret).
 * Si MySQL n'est pas joignable, les tests concernés sont ignorés (et non en échec) :
 * mvn package reste possible sur une machine sans base.
 */
final class BaseMySql {

    static final String UTILISATEUR = System.getProperty("db.user", "root");
    static final String MOT_DE_PASSE = System.getProperty("db.password", "");
    static final String SERVEUR = System.getProperty("db.serveur", "jdbc:mysql://localhost:3306/");
    static final String PARAMS = "?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=2000";

    private BaseMySql() {
    }

    static boolean serveurDisponible() {
        try (Connection c = DriverManager.getConnection(SERVEUR + PARAMS, UTILISATEUR, MOT_DE_PASSE)) {
            return c.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    /** Vrai si la base existe et contient la table donnée (schema.sql déjà exécuté). */
    static boolean tableExiste(String base, String table) {
        try (Connection c = DriverManager.getConnection(SERVEUR + base + PARAMS, UTILISATEUR, MOT_DE_PASSE);
             ResultSet rs = c.getMetaData().getTables(base, null, table, null)) {
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }

    static String url(String base) {
        return SERVEUR + base + PARAMS + "&createDatabaseIfNotExist=true";
    }
}
