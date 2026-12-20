package ma.uir.awd.metier.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.metier.IFacturationMetier;
import ma.uir.awd.metier.ILocationMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.metier.VehiculeIndisponibleException;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutLocation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;

public class LocationMetierImpl implements ILocationMetier {

    private final ILocationDao locationDao;
    private final IReservationDao reservationDao;
    private final IVehiculeDao vehiculeDao;
    private final IUtilisateurDao utilisateurDao;
    private final IFactureDao factureDao;
    private final IFacturationMetier facturation;

    public LocationMetierImpl(ILocationDao locationDao, IReservationDao reservationDao, IVehiculeDao vehiculeDao,
                              IUtilisateurDao utilisateurDao, IFactureDao factureDao, IFacturationMetier facturation) {
        this.locationDao = locationDao;
        this.reservationDao = reservationDao;
        this.vehiculeDao = vehiculeDao;
        this.utilisateurDao = utilisateurDao;
        this.factureDao = factureDao;
        this.facturation = facturation;
    }

    @Override
    public Location demarrer(Long reservationId, Long agentId, int kmDepart, int carburantDepart) {
        Reservation r = Verif.trouve(reservationDao.findById(reservationId), "Réservation introuvable.");
        if (r.getStatut() != StatutReservation.CONFIRMEE) {
            throw new MetierException("Cette réservation n'est pas à démarrer (statut : " + r.getStatut().getLibelle() + ").");
        }
        LocalDate aujourdhui = LocalDate.now();
        if (aujourdhui.isBefore(r.getDateDebut())) {
            throw new ValidationException("Le pick-up n'est possible qu'à partir du " + r.getDateDebut() + ".");
        }
        if (aujourdhui.isAfter(r.getDateFin())) {
            throw new ValidationException("Cette réservation a expiré le " + r.getDateFin() + ".");
        }
        Vehicule v = r.getVehicule();
        if (v.getStatut() == StatutVehicule.EN_MAINTENANCE) {
            throw new VehiculeIndisponibleException("Le véhicule est en maintenance : terminez la maintenance avant le pick-up.");
        }
        if (v.getStatut() == StatutVehicule.LOUE) {
            throw new VehiculeIndisponibleException("Le véhicule n'a pas encore été rendu par le client précédent.");
        }
        if (kmDepart < v.getKilometrage()) {
            throw new ValidationException("kmDepart", "Le kilométrage de départ ne peut pas être inférieur au compteur ("
                    + v.getKilometrage() + " km).");
        }
        Verif.pourcentage(carburantDepart, "carburantDepart", "Le niveau de carburant");
        Utilisateur u = utilisateurDao.findById(agentId);
        if (!(u instanceof Agent)) {
            throw new MetierException("Seul un agent peut démarrer une location.");
        }

        Location l = new Location();
        l.setReservation(r);
        l.setAgent((Agent) u);
        l.setDateDepart(aujourdhui);
        l.setDateRetourPrevue(r.getDateFin());
        l.setKmDepart(kmDepart);
        l.setCarburantDepart(carburantDepart);
        l.setStatut(StatutLocation.EN_COURS);
        locationDao.save(l);

        r.setStatut(StatutReservation.CONVERTIE);
        reservationDao.update(r);
        v.setStatut(StatutVehicule.LOUE);
        v.setKilometrage(kmDepart);
        vehiculeDao.update(v);
        return l;
    }

    @Override
    public Facture enregistrerRetour(Long locationId, LocalDate dateRetour, int kmRetour, int carburantRetour) {
        Location l = Verif.trouve(locationDao.findById(locationId), "Location introuvable.");
        if (l.getStatut() != StatutLocation.EN_COURS) {
            throw new MetierException("Cette location est déjà terminée.");
        }
        LocalDate retour = dateRetour == null ? LocalDate.now() : dateRetour;
        if (retour.isBefore(l.getDateDepart())) {
            throw new ValidationException("dateRetour", "La date de retour ne peut pas précéder le départ (" + l.getDateDepart() + ").");
        }
        if (retour.isAfter(LocalDate.now())) {
            throw new ValidationException("dateRetour", "La date de retour ne peut pas être dans le futur.");
        }
        if (kmRetour < l.getKmDepart()) {
            throw new ValidationException("kmRetour", "Le kilométrage de retour doit être supérieur ou égal au départ ("
                    + l.getKmDepart() + " km).");
        }
        Verif.pourcentage(carburantRetour, "carburantRetour", "Le niveau de carburant");

        l.setDateRetourReelle(retour);
        l.setKmRetour(kmRetour);
        l.setCarburantRetour(carburantRetour);
        l.setStatut(StatutLocation.TERMINEE);
        locationDao.update(l);

        Vehicule v = l.getReservation().getVehicule();
        v.setKilometrage(kmRetour);
        v.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeDao.update(v);

        Facture f = facturation.calculer(l);
        factureDao.save(f);
        l.setFacture(f);
        return f;
    }

    @Override
    public List<Location> locationsDe(Long agentId) {
        return locationDao.findByAgent(agentId);
    }

    @Override
    public List<Location> enCours() {
        return locationDao.findEnCours();
    }

    @Override
    public List<Location> enRetard() {
        return locationDao.findEnCours().stream().filter(Location::isEnRetard).collect(Collectors.toList());
    }

    @Override
    public List<Location> historique() {
        return locationDao.findHistorique();
    }

    @Override
    public Location trouver(Long id) {
        return locationDao.findById(id);
    }
}
