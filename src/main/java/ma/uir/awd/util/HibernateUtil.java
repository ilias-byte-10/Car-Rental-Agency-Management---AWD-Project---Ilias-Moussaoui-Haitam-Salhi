package ma.uir.awd.util;

import java.util.Map;
import java.util.Properties;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Une seule SessionFactory pour toute l'application, construite à partir de hibernate.cfg.xml.
 *
 * <p>Les paramètres de connexion peuvent être surchargés sans recompiler, par des propriétés système
 * (-Ddb.url=… -Ddb.user=… -Ddb.password=…) ou, pour les tests, par {@link #configurer(Map)}.</p>
 */
public final class HibernateUtil {

    private static volatile SessionFactory sessionFactory;
    private static Properties surcharges = new Properties();

    private HibernateUtil() {
    }

    public static SessionFactory getSessionFactory() {
        SessionFactory sf = sessionFactory;
        if (sf == null) {
            synchronized (HibernateUtil.class) {
                sf = sessionFactory;
                if (sf == null) {
                    sf = construire();
                    sessionFactory = sf;
                }
            }
        }
        return sf;
    }

    /** Remplace la configuration (utilisé par les tests DAO pour pointer sur car_rental_test). */
    public static synchronized void configurer(Map<String, String> proprietes) {
        fermer();
        surcharges = new Properties();
        surcharges.putAll(proprietes);
    }

    public static synchronized void fermer() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }

    private static SessionFactory construire() {
        Configuration cfg = new Configuration().configure("hibernate.cfg.xml");
        // Configuration (API historique) impose PhysicalNamingStrategyStandardImpl et ignore la
        // propriété hibernate.physical_naming_strategy : on applique donc la stratégie explicitement.
        cfg.setPhysicalNamingStrategy(new SnakeCaseNamingStrategy());
        surchargerDepuisSysteme(cfg, "db.url", "hibernate.connection.url");
        surchargerDepuisSysteme(cfg, "db.user", "hibernate.connection.username");
        surchargerDepuisSysteme(cfg, "db.password", "hibernate.connection.password");
        surchargerDepuisSysteme(cfg, "db.hbm2ddl", "hibernate.hbm2ddl.auto");
        for (String cle : surcharges.stringPropertyNames()) {
            cfg.setProperty(cle, surcharges.getProperty(cle));
        }
        return cfg.buildSessionFactory();
    }

    private static void surchargerDepuisSysteme(Configuration cfg, String propSysteme, String propHibernate) {
        String valeur = System.getProperty(propSysteme);
        if (valeur != null) {
            cfg.setProperty(propHibernate, valeur);
        }
    }
}
