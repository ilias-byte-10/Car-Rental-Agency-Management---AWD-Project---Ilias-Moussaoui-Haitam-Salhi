package ma.uir.awd.metier.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashSet;
import java.util.List;
import ma.uir.awd.dao.IEquipementDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.metier.ConflitReservationException;
import ma.uir.awd.metier.IReservationMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.metier.VehiculeIndisponibleException;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Equipement;
import ma.uir.awd.model.Reservation;
import ma.uir.awd.model.StatutReservation;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.model.Vehicule;

public class ReservationMetierImpl implements IReservationMetier {

    static final int DUREE_MAX_JOURS = 60;

    private final IReservationDao reservationDao;
    private final IVehiculeDao vehiculeDao;
    private final IEquipementDao equipementDao;
    private final IUtilisateurDao utilisateurDao;

    public ReservationMetierImpl(IReservationDao reservationDao, IVehiculeDao vehiculeDao,
                                 IEquipementDao equipementDao, IUtilisateurDao utilisateurDao) {
        this.reservationDao = reservationDao;
        this.vehiculeDao = vehiculeDao;
        this.equipementDao = equipementDao;
        this.utilisateurDao = utilisateurDao;
    }

    /** Séquence de la slide 18 : findById → maintenance ? → countConflits → save. */
    @Override
    public Reservation reserver(Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin, List<Long> equipementIds) {
        VehiculeMetierImpl.verifierPeriode(debut, fin);
        if (ChronoUnit.DAYS.between(debut, fin) > DUREE_MAX_JOURS) {
            throw new ValidationException("dateFin", "Une réservation ne peut pas dépasser " + DUREE_MAX_JOURS + " jours.");
        }
        Utilisateur u = utilisateurDao.findById(clientId);
        if (!(u instanceof Client)) {
            throw new MetierException("Seul un client peut réserver.");
        }
        Vehicule v = vehiculeDao.findById(vehiculeId);
        if (v == null) {
            throw new ValidationException("vehiculeId", "Véhicule introuvable.");
        }
        if (v.getStatut() == StatutVehicule.EN_MAINTENANCE) {
            throw new VehiculeIndisponibleException("Le véhicule " + v.getLibelle() + " est en maintenance : il n'est pas réservable.");
        }
        if (reservationDao.countConflits(vehiculeId, debut, fin) > 0) {
            throw new ConflitReservationException("Le véhicule " + v.getLibelle()
                    + " est déjà réservé sur une partie de cette période. Choisissez d'autres dates ou un autre véhicule.");
        }
        List<Equipement> equipements = equipementDao.findByIds(equipementIds);
        if (equipementIds != null && equipements.size() != new LinkedHashSet<>(equipementIds).size()) {
            throw new ValidationException("equipementIds", "Un équipement sélectionné n'existe plus.");
        }

        Reservation r = new Reservation();
        r.setClient((Client) u);
        r.setVehicule(v);
        r.setDateDebut(debut);
        r.setDateFin(fin);
        r.setDateCreation(LocalDateTime.now());
        r.setStatut(StatutReservation.CONFIRMEE);
        r.setEquipements(new LinkedHashSet<>(equipements));
        return reservationDao.save(r);
    }

    @Override
    public boolean estDisponible(Long vehiculeId, LocalDate debut, LocalDate fin) {
        Vehicule v = vehiculeDao.findById(vehiculeId);
        return v != null
                && v.getStatut() != StatutVehicule.EN_MAINTENANCE
                && reservationDao.countConflits(vehiculeId, debut, fin) == 0;
    }

    @Override
    public void annuler(Long reservationId, Long clientId) {
        Reservation r = Verif.trouve(reservationDao.findById(reservationId), "Réservation introuvable.");
        if (!r.getClient().getId().equals(clientId)) {
            throw new MetierException("Cette réservation ne vous appartient pas.");
        }
        if (r.getStatut() != StatutReservation.CONFIRMEE) {
            throw new MetierException("Seule une réservation confirmée peut être annulée (statut actuel : "
                    + r.getStatut().getLibelle() + ").");
        }
        r.setStatut(StatutReservation.ANNULEE);
        reservationDao.update(r);
    }

    @Override
    public List<Reservation> reservationsDe(Long clientId) {
        return reservationDao.findByClient(clientId);
    }

    @Override
    public List<Reservation> aConvertir() {
        return reservationDao.findByStatut(StatutReservation.CONFIRMEE);
    }

    @Override
    public Reservation trouver(Long id) {
        return reservationDao.findById(id);
    }
}
