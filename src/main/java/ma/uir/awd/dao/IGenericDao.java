package ma.uir.awd.dao;

import java.io.Serializable;
import java.util.List;

/** CRUD commun à tous les DAO, écrit une seule fois dans GenericDaoImpl. */
public interface IGenericDao<T, ID extends Serializable> {

    T save(T entite);

    T update(T entite);

    void delete(T entite);

    T findById(ID id);

    List<T> findAll();
}
