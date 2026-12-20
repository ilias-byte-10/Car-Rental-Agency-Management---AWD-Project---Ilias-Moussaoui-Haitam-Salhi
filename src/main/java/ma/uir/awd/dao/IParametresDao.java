package ma.uir.awd.dao;

import ma.uir.awd.model.Parametres;

public interface IParametresDao extends IGenericDao<Parametres, Long> {

    /** L'unique ligne de paramètres, ou null si la table est vide. */
    Parametres getParametres();
}
