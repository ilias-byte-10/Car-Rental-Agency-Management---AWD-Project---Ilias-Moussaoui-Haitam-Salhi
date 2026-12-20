package ma.uir.awd.util;

import java.util.Locale;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

/**
 * Traduit les noms Java (camelCase) en noms SQL (snake_case) :
 * dateDebut → date_debut, motDePasseHash → mot_de_passe_hash, ModeleML → modele_ml.
 * Ainsi le mapping colle à sql/schema.sql sans répéter @Column(name = …) partout.
 */
public class SnakeCaseNamingStrategy extends PhysicalNamingStrategyStandardImpl {

    private static final long serialVersionUID = 1L;

    @Override
    public Identifier toPhysicalTableName(Identifier name, JdbcEnvironment context) {
        return convertir(name);
    }

    @Override
    public Identifier toPhysicalColumnName(Identifier name, JdbcEnvironment context) {
        return convertir(name);
    }

    static String versSnakeCase(String texte) {
        return texte.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
    }

    private static Identifier convertir(Identifier name) {
        if (name == null) {
            return null;
        }
        return Identifier.toIdentifier(versSnakeCase(name.getText()), name.isQuoted());
    }
}
