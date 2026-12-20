package ma.uir.awd.metier;

import java.time.LocalDate;
import java.util.List;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;

/** Pick-up et retour. Règles : statuts mis à jour automatiquement, km retour ≥ km départ. */
public interface ILocationMetier {

    /** Pick-up : réservation CONFIRMEE → CONVERTIE, véhicule → LOUE, location EN_COURS. */
    Location demarrer(Long reservationId, Long agentId, int kmDepart, int carburantDepart);

    /** Retour : location → TERMINEE, véhicule → DISPONIBLE, facture calculée et enregistrée. */
    Facture enregistrerRetour(Long locationId, LocalDate dateRetour, int kmRetour, int carburantRetour);

    List<Location> locationsDe(Long agentId);

    List<Location> enCours();

    List<Location> enRetard();

    List<Location> historique();

    Location trouver(Long id);
}
