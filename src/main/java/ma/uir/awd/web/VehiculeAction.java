package ma.uir.awd.web;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import ma.uir.awd.metier.ICategorieMetier;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.BoiteVitesse;
import ma.uir.awd.model.Carburant;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.StatutVehicule;
import ma.uir.awd.model.Vehicule;
import ma.uir.awd.util.Fabrique;

/** Gestion de la flotte par l'agent : liste avec statuts, ajout, modification, suppression. */
public class VehiculeAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IVehiculeMetier metier = Fabrique.vehiculeMetier();
    private final transient ICategorieMetier categorieMetier = Fabrique.categorieMetier();

    private Long id;
    private String marque;
    private String modele;
    private String immatriculation;
    private String carburant;
    private String boite;
    private String nbPlaces;
    private String tarifJournalier;
    private String kilometrage;
    private String photo;
    private String categorieId;
    private String statut;

    public String lister() {
        return SUCCESS;
    }

    /** GET vehicule.action[?id=…] : formulaire d'ajout ou de modification. */
    public String formulaire() {
        if (id != null) {
            Vehicule v = metier.trouver(id);
            if (v == null) {
                flashErreur("Véhicule introuvable.");
                return REDIRECTION;
            }
            marque = v.getMarque();
            modele = v.getModele();
            immatriculation = v.getImmatriculation();
            carburant = v.getCarburant().name();
            boite = v.getBoite().name();
            nbPlaces = String.valueOf(v.getNbPlaces());
            tarifJournalier = v.getTarifJournalier().toPlainString();
            kilometrage = String.valueOf(v.getKilometrage());
            photo = v.getPhoto();
            categorieId = String.valueOf(v.getCategorie().getId());
            statut = v.getStatut().getLibelle();
        } else {
            nbPlaces = "5";
            kilometrage = "0";
        }
        return SUCCESS;
    }

    /** POST enregistrerVehicule.action. */
    public String enregistrer() {
        Carburant c = enumeration(Carburant.class, carburant, "carburant", "Le carburant");
        BoiteVitesse b = enumeration(BoiteVitesse.class, boite, "boite", "La boîte de vitesses");
        Integer places = entier(nbPlaces, "nbPlaces", "Le nombre de places", true);
        BigDecimal tarif = decimal(tarifJournalier, "tarifJournalier", "Le tarif journalier", true);
        Integer km = entier(kilometrage, "kilometrage", "Le kilométrage", true);
        Integer cat = entier(categorieId, "categorieId", "La catégorie", true);
        if (hasErrors()) {
            return INPUT;
        }
        Vehicule v = new Vehicule();
        v.setId(id);
        v.setMarque(marque);
        v.setModele(modele);
        v.setImmatriculation(immatriculation);
        v.setCarburant(c);
        v.setBoite(b);
        v.setNbPlaces(places);
        v.setTarifJournalier(tarif);
        v.setKilometrage(km);
        v.setPhoto(vide(photo) ? null : photo.trim());
        try {
            Vehicule enregistre = metier.enregistrer(v, cat.longValue());
            flash("Véhicule " + enregistre.getLibelle() + " enregistré.");
            return REDIRECTION;
        } catch (MetierException e) {
            return erreur(e);
        }
    }

    /** POST supprimerVehicule.action : refusé si le véhicule a un historique. */
    public String supprimer() {
        try {
            metier.supprimer(id);
            flash("Véhicule supprimé.");
        } catch (MetierException e) {
            flashErreur(e.getMessage());
        }
        return REDIRECTION;
    }

    // ------------------------------------------------------------------ données des vues

    public List<Vehicule> getVehicules() {
        return metier.lister();
    }

    public Map<StatutVehicule, Long> getCompteurs() {
        return metier.compterParStatut();
    }

    public List<Categorie> getCategories() {
        return categorieMetier.lister();
    }

    public Carburant[] getCarburants() {
        return Carburant.values();
    }

    public BoiteVitesse[] getBoites() {
        return BoiteVitesse.values();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }
    public String getBoite() { return boite; }
    public void setBoite(String boite) { this.boite = boite; }
    public String getNbPlaces() { return nbPlaces; }
    public void setNbPlaces(String nbPlaces) { this.nbPlaces = nbPlaces; }
    public String getTarifJournalier() { return tarifJournalier; }
    public void setTarifJournalier(String tarifJournalier) { this.tarifJournalier = tarifJournalier; }
    public String getKilometrage() { return kilometrage; }
    public void setKilometrage(String kilometrage) { this.kilometrage = kilometrage; }
    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
    public String getCategorieId() { return categorieId; }
    public void setCategorieId(String categorieId) { this.categorieId = categorieId; }
    public String getStatut() { return statut; }
}
