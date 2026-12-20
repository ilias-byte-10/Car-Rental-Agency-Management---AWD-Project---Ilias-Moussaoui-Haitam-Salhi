package ma.uir.awd.dao.impl;

import java.util.List;
import ma.uir.awd.dao.IModeleMLDao;
import ma.uir.awd.model.ModeleML;

public class ModeleMLDaoImpl extends GenericDaoImpl<ModeleML, Long> implements IModeleMLDao {

    public ModeleMLDaoImpl() {
        super(ModeleML.class);
    }

    @Override
    public ModeleML findActif() {
        return session()
                .createQuery("from ModeleML m where m.actif = true order by m.entraineLe desc", ModeleML.class)
                .setMaxResults(1)
                .uniqueResultOptional()
                .orElse(null);
    }

    @Override
    public List<ModeleML> findHistorique() {
        return session()
                .createQuery("from ModeleML m order by m.entraineLe desc, m.id desc", ModeleML.class)
                .getResultList();
    }
}
