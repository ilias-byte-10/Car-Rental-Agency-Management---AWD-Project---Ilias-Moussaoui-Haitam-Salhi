package ma.uir.awd.dao.impl;

import java.util.List;
import ma.uir.awd.dao.ICategorieDao;
import ma.uir.awd.model.Categorie;

public class CategorieDaoImpl extends GenericDaoImpl<Categorie, Long> implements ICategorieDao {

    public CategorieDaoImpl() {
        super(Categorie.class);
    }

    /** Liste triée par libellé (pour les listes déroulantes). */
    @Override
    public List<Categorie> findAll() {
        return session().createQuery("from Categorie c order by c.libelle", Categorie.class).getResultList();
    }
}
