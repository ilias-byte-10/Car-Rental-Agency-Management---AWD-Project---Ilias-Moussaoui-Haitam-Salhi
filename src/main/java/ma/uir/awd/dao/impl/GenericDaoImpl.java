package ma.uir.awd.dao.impl;

import java.io.Serializable;
import java.util.List;
import javax.persistence.PersistenceException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import ma.uir.awd.dao.DaoException;
import ma.uir.awd.dao.IGenericDao;
import ma.uir.awd.util.HibernateUtil;
import org.hibernate.Session;

/**
 * CRUD écrit une seule fois. Chaque DAO spécifique hérite de cette classe et n'ajoute que ses requêtes.
 * La session est celle de la transaction courante (contexte « thread ») : c'est l'appelant
 * (intercepteur web, test, listener) qui ouvre et ferme la transaction.
 */
public abstract class GenericDaoImpl<T, ID extends Serializable> implements IGenericDao<T, ID> {

    protected final Class<T> entityClass;

    protected GenericDaoImpl(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    protected Session session() {
        return HibernateUtil.getSessionFactory().getCurrentSession();
    }

    @Override
    public T save(T entite) {
        try {
            session().persist(entite);
            session().flush();
            return entite;
        } catch (PersistenceException e) {
            throw echec("Enregistrement impossible", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public T update(T entite) {
        try {
            return (T) session().merge(entite);
        } catch (PersistenceException e) {
            throw echec("Mise à jour impossible", e);
        }
    }

    @Override
    public void delete(T entite) {
        try {
            Session s = session();
            s.delete(s.contains(entite) ? entite : s.merge(entite));
            s.flush();
        } catch (PersistenceException e) {
            throw echec("Suppression impossible : l'élément est encore utilisé", e);
        }
    }

    @Override
    public T findById(ID id) {
        return id == null ? null : session().get(entityClass, id);
    }

    @Override
    public List<T> findAll() {
        CriteriaBuilder cb = session().getCriteriaBuilder();
        CriteriaQuery<T> requete = cb.createQuery(entityClass);
        requete.select(requete.from(entityClass));
        return session().createQuery(requete).getResultList();
    }

    /** Une erreur de flush laisse la session inutilisable : on marque la transaction pour annulation. */
    private DaoException echec(String message, PersistenceException cause) {
        session().getTransaction().markRollbackOnly();
        return new DaoException(message, cause);
    }
}
