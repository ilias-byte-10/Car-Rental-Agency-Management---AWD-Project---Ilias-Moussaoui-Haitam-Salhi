package ma.uir.awd.web;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import ma.uir.awd.metier.IRisqueRetardMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ml.MetriquesModele;
import ma.uir.awd.util.Fabrique;
import ma.uir.awd.util.HibernateUtil;
import ma.uir.awd.util.Tx;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Démarrage de l'application (slide 20) : le modèle ML est chargé UNE fois, ici, jamais à chaque requête.
 * Au tout premier lancement (aucun modèle enregistré), il est entraîné sur l'historique de la base.
 * Si la base est absente, l'application démarre quand même : les pages l'indiqueront.
 */
public class DemarrageListener implements ServletContextListener {

    private static final Logger LOG = LogManager.getLogger(DemarrageListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            Tx.run(() -> {
                IRisqueRetardMetier risque = Fabrique.risqueRetardMetier();
                risque.charger();
                if (!risque.estPret()) {
                    LOG.info("Aucun modèle de risque de retard : premier entraînement sur l'historique…");
                    try {
                        MetriquesModele m = risque.entrainer();
                        LOG.info("Modèle entraîné : F1 = {} (meilleure baseline : {})",
                                String.format("%.3f", m.getF1Modele()), String.format("%.3f", m.getF1Baseline()));
                    } catch (MetierException e) {
                        LOG.warn("Modèle non entraîné : {}", e.getMessage());
                    }
                }
            });
        } catch (RuntimeException e) {
            LOG.error("Initialisation incomplète (base car_rental importée et joignable ?) : {}", e.getMessage(), e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        HibernateUtil.fermer();
        // Évite les fuites mémoire au redéploiement à chaud sous Tomcat
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Enumeration<Driver> pilotes = DriverManager.getDrivers();
        while (pilotes.hasMoreElements()) {
            Driver d = pilotes.nextElement();
            if (d.getClass().getClassLoader() == cl) {
                try {
                    DriverManager.deregisterDriver(d);
                } catch (SQLException e) {
                    LOG.warn("Pilote JDBC non désenregistré : {}", e.getMessage());
                }
            }
        }
        AbandonedConnectionCleanupThread.checkedShutdown();
    }
}
