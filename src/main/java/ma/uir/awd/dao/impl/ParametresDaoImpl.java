package ma.uir.awd.dao.impl;

import ma.uir.awd.dao.IParametresDao;
import ma.uir.awd.model.Parametres;

public class ParametresDaoImpl extends GenericDaoImpl<Parametres, Long> implements IParametresDao {

    public ParametresDaoImpl() {
        super(Parametres.class);
    }

    @Override
    public Parametres getParametres() {
        return session()
                .createQuery("from Parametres p order by p.id", Parametres.class)
                .setMaxResults(1)
                .uniqueResultOptional()
                .orElse(null);
    }
}
