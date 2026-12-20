package ma.uir.awd.dao;

import java.time.LocalDate;
import java.util.List;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Vehicule;

public interface IVehiculeDao extends IGenericDao<Vehicule, Long> {

    /** Recherche multicritère (critères facultatifs). */
    List<Vehicule> rechercher(CritereRecherche critere);

    /** Véhicules hors maintenance sans réservation active qui chevauche [debut, fin]. */
    List<Vehicule> findDisponibles(LocalDate debut, LocalDate fin);
}
