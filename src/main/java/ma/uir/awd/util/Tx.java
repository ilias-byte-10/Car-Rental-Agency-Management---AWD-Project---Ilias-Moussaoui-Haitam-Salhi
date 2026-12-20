package ma.uir.awd.util;

import java.util.concurrent.Callable;
import java.util.function.Supplier;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.resource.transaction.spi.TransactionStatus;

/**
 * Unité de travail : ouvre une transaction sur la session courante (contexte « thread »),
 * exécute le travail, puis valide ou annule.
 *
 * <p>Si une transaction est déjà active (cas d'une requête web encadrée par
 * TransactionInterceptor), le travail s'y joint simplement. Le métier n'appelle jamais cette
 * classe : ce sont la couche web, le listener de démarrage et les tests qui délimitent les transactions.</p>
 */
public final class Tx {

    private Tx() {
    }

    public static <R> R exec(Supplier<R> travail) {
        try {
            return execChecked(travail::get);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static void run(Runnable travail) {
        exec(() -> {
            travail.run();
            return null;
        });
    }

    /** Variante pour un travail qui lève des exceptions vérifiées (ActionInvocation.invoke()). */
    public static <R> R execChecked(Callable<R> travail) throws Exception {
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction tx = session.getTransaction();
        if (tx.isActive()) {
            return travail.call();
        }
        tx.begin();
        try {
            R resultat = travail.call();
            terminer(tx, false);
            return resultat;
        } catch (Exception e) {
            annuler(tx);
            throw e;
        }
    }

    /** Valide la transaction, sauf si elle a été marquée « rollback » ou si on le demande. */
    public static void terminer(Transaction tx, boolean forcerAnnulation) {
        if (forcerAnnulation || tx.getStatus() == TransactionStatus.MARKED_ROLLBACK) {
            annuler(tx);
        } else if (tx.isActive()) {
            tx.commit();
        }
    }

    public static void annuler(Transaction tx) {
        if (tx.getStatus().canRollback()) {
            tx.rollback();
        }
    }
}
