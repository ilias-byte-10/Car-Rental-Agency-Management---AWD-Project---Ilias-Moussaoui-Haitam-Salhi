package ma.uir.awd.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/** Lit application.properties (classpath). Une propriété système du même nom l'emporte. */
public final class AppConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("application.properties illisible", e);
        }
    }

    private AppConfig() {
    }

    public static String get(String cle, String defaut) {
        String valeur = System.getProperty(cle, PROPS.getProperty(cle, defaut));
        return valeur == null ? null : valeur.replace("${user.home}", System.getProperty("user.home"));
    }

    /** Dossier où sont écrits les fichiers .ser des modèles entraînés. */
    public static Path dossierModeles() {
        return Paths.get(get("ml.dossier", "${user.home}/car-rental-ml"));
    }

    public static int nbArbres() {
        return Integer.parseInt(get("ml.arbres", "200"));
    }
}
