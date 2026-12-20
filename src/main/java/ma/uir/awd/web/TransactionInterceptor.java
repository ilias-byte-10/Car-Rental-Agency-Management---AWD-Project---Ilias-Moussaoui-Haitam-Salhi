package ma.uir.awd.web;

import com.opensymphony.xwork2.Action;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;
import ma.uir.awd.util.HibernateUtil;
import ma.uir.awd.util.Tx;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.resource.transaction.spi.TransactionStatus;

/**
 * Une transaction Hibernate par requête (« session-per-request ») :
 * <ul>
 *   <li>ouverte avant l'action, elle reste ouverte pendant le rendu de la JSP (chargement LAZY possible) ;</li>
 *   <li>juste avant le rendu, les modifications sont envoyées à la base (flush) : une violation de contrainte
 *       produit la page d'erreur au lieu d'un faux « succès » ;</li>
 *   <li>annulée si l'action renvoie « input » / « erreur » ou lève une exception, validée sinon.</li>
 * </ul>
 * Le métier, lui, ne connaît ni Hibernate ni les transactions.
 */
public class TransactionInterceptor extends AbstractInterceptor {

    private static final long serialVersionUID = 1L;

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        return Tx.execChecked(() -> {
            invocation.addPreResultListener((inv, resultat) -> {
                Session session = HibernateUtil.getSessionFactory().getCurrentSession();
                Transaction tx = session.getTransaction();
                if (Action.INPUT.equals(resultat) || resultat.startsWith("erreur")) {
                    tx.markRollbackOnly();
                } else if (tx.isActive() && tx.getStatus() != TransactionStatus.MARKED_ROLLBACK) {
                    session.flush();
                }
            });
            return invocation.invoke();
        });
    }
}
