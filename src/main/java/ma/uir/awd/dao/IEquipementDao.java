package ma.uir.awd.dao;

import java.util.Collection;
import java.util.List;
import ma.uir.awd.model.Equipement;

public interface IEquipementDao extends IGenericDao<Equipement, Long> {

    List<Equipement> findByIds(Collection<Long> ids);
}
