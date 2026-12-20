package ma.uir.awd.dao.impl;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import ma.uir.awd.dao.IEquipementDao;
import ma.uir.awd.model.Equipement;

public class EquipementDaoImpl extends GenericDaoImpl<Equipement, Long> implements IEquipementDao {

    public EquipementDaoImpl() {
        super(Equipement.class);
    }

    @Override
    public List<Equipement> findAll() {
        return session().createQuery("from Equipement e order by e.libelle", Equipement.class).getResultList();
    }

    @Override
    public List<Equipement> findByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return session()
                .createQuery("from Equipement e where e.id in (:ids) order by e.libelle", Equipement.class)
                .setParameterList("ids", ids)
                .getResultList();
    }
}
