package ma.uir.awd.util;

import ma.uir.awd.dao.ICategorieDao;
import ma.uir.awd.dao.IEquipementDao;
import ma.uir.awd.dao.IFactureDao;
import ma.uir.awd.dao.ILocationDao;
import ma.uir.awd.dao.IMaintenanceDao;
import ma.uir.awd.dao.IModeleMLDao;
import ma.uir.awd.dao.IParametresDao;
import ma.uir.awd.dao.IReservationDao;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.dao.IVehiculeDao;
import ma.uir.awd.dao.impl.CategorieDaoImpl;
import ma.uir.awd.dao.impl.EquipementDaoImpl;
import ma.uir.awd.dao.impl.FactureDaoImpl;
import ma.uir.awd.dao.impl.LocationDaoImpl;
import ma.uir.awd.dao.impl.MaintenanceDaoImpl;
import ma.uir.awd.dao.impl.ModeleMLDaoImpl;
import ma.uir.awd.dao.impl.ParametresDaoImpl;
import ma.uir.awd.dao.impl.ReservationDaoImpl;
import ma.uir.awd.dao.impl.UtilisateurDaoImpl;
import ma.uir.awd.dao.impl.VehiculeDaoImpl;
import ma.uir.awd.metier.IAuthMetier;
import ma.uir.awd.metier.ICategorieMetier;
import ma.uir.awd.metier.IEquipementMetier;
import ma.uir.awd.metier.IFacturationMetier;
import ma.uir.awd.metier.ILocationMetier;
import ma.uir.awd.metier.IParametreMetier;
import ma.uir.awd.metier.IReservationMetier;
import ma.uir.awd.metier.IRisqueRetardMetier;
import ma.uir.awd.metier.IStatistiqueMetier;
import ma.uir.awd.metier.IUtilisateurMetier;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.impl.AuthMetierImpl;
import ma.uir.awd.metier.impl.CategorieMetierImpl;
import ma.uir.awd.metier.impl.EquipementMetierImpl;
import ma.uir.awd.metier.impl.FacturationMetierImpl;
import ma.uir.awd.metier.impl.LocationMetierImpl;
import ma.uir.awd.metier.impl.ParametreMetierImpl;
import ma.uir.awd.metier.impl.ReservationMetierImpl;
import ma.uir.awd.metier.impl.RisqueRetardMetierImpl;
import ma.uir.awd.metier.impl.StatistiqueMetierImpl;
import ma.uir.awd.metier.impl.UtilisateurMetierImpl;
import ma.uir.awd.metier.impl.VehiculeMetierImpl;

/**
 * Petite fabrique : seul endroit qui connaît les implémentations. Elle assemble les DAO
 * et les injecte (par constructeur) dans les objets métier. Les actions Struts ne voient
 * que les interfaces IXxxMetier : on peut changer un DAO sans toucher au web.
 * Tous les objets sont sans état (hors modèle ML) : une instance unique suffit.
 */
public final class Fabrique {

    // ----- DAO
    private static final IUtilisateurDao UTILISATEUR_DAO = new UtilisateurDaoImpl();
    private static final ICategorieDao CATEGORIE_DAO = new CategorieDaoImpl();
    private static final IVehiculeDao VEHICULE_DAO = new VehiculeDaoImpl();
    private static final IMaintenanceDao MAINTENANCE_DAO = new MaintenanceDaoImpl();
    private static final IEquipementDao EQUIPEMENT_DAO = new EquipementDaoImpl();
    private static final IReservationDao RESERVATION_DAO = new ReservationDaoImpl();
    private static final ILocationDao LOCATION_DAO = new LocationDaoImpl();
    private static final IFactureDao FACTURE_DAO = new FactureDaoImpl();
    private static final IParametresDao PARAMETRES_DAO = new ParametresDaoImpl();
    private static final IModeleMLDao MODELE_ML_DAO = new ModeleMLDaoImpl();

    // ----- Métier
    private static final IAuthMetier AUTH = new AuthMetierImpl(UTILISATEUR_DAO);
    private static final IUtilisateurMetier UTILISATEUR = new UtilisateurMetierImpl(UTILISATEUR_DAO);
    private static final ICategorieMetier CATEGORIE = new CategorieMetierImpl(CATEGORIE_DAO);
    private static final IEquipementMetier EQUIPEMENT = new EquipementMetierImpl(EQUIPEMENT_DAO);
    private static final IVehiculeMetier VEHICULE = new VehiculeMetierImpl(VEHICULE_DAO, MAINTENANCE_DAO, CATEGORIE_DAO);
    private static final IReservationMetier RESERVATION =
            new ReservationMetierImpl(RESERVATION_DAO, VEHICULE_DAO, EQUIPEMENT_DAO, UTILISATEUR_DAO);
    private static final IFacturationMetier FACTURATION = new FacturationMetierImpl(PARAMETRES_DAO, FACTURE_DAO);
    private static final ILocationMetier LOCATION = new LocationMetierImpl(LOCATION_DAO, RESERVATION_DAO,
            VEHICULE_DAO, UTILISATEUR_DAO, FACTURE_DAO, FACTURATION);
    private static final IStatistiqueMetier STATISTIQUE = new StatistiqueMetierImpl(FACTURE_DAO);
    private static final IParametreMetier PARAMETRE = new ParametreMetierImpl(PARAMETRES_DAO);
    private static final IRisqueRetardMetier RISQUE_RETARD = new RisqueRetardMetierImpl(LOCATION_DAO, MODELE_ML_DAO,
            AppConfig.dossierModeles(), AppConfig.nbArbres());

    private Fabrique() {
    }

    public static IAuthMetier authMetier() { return AUTH; }
    public static IUtilisateurMetier utilisateurMetier() { return UTILISATEUR; }
    public static ICategorieMetier categorieMetier() { return CATEGORIE; }
    public static IEquipementMetier equipementMetier() { return EQUIPEMENT; }
    public static IVehiculeMetier vehiculeMetier() { return VEHICULE; }
    public static IReservationMetier reservationMetier() { return RESERVATION; }
    public static ILocationMetier locationMetier() { return LOCATION; }
    public static IFacturationMetier facturationMetier() { return FACTURATION; }
    public static IStatistiqueMetier statistiqueMetier() { return STATISTIQUE; }
    public static IParametreMetier parametreMetier() { return PARAMETRE; }
    public static IRisqueRetardMetier risqueRetardMetier() { return RISQUE_RETARD; }
}
