package ma.uir.awd.metier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Maintenance;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;

/** Flotte et maintenance. Règle : un véhicule en maintenance n'est pas réservable. */
public interface IVehiculeMetier {

    List<Vehicule> lister();

    Vehicule trouver(Long id);

    Vehicule enregistrer(Vehicule vehicule, Long categorieId);

    void supprimer(Long id);

    List<Vehicule> rechercher(CritereRecherche critere);

    List<Vehicule> disponibles(LocalDate debut, LocalDate fin);

    /** DISPONIBLE → EN_MAINTENANCE et ouverture d'une ligne de maintenance. */
    Maintenance mettreEnMaintenance(Long vehiculeId, Maintenance maintenance);

    /** EN_MAINTENANCE → DISPONIBLE et clôture de la maintenance en cours. */
    Maintenance terminerMaintenance(Long vehiculeId, LocalDate dateFin, BigDecimal cout);

    List<Maintenance> maintenancesDe(Long vehiculeId);

    Map<StatutVehicule, Long> compterParStatut();
}
