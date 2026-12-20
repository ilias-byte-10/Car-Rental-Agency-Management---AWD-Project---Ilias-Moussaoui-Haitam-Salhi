package ma.uir.awd.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import ma.uir.awd.metier.ICategorieMetier;
import ma.uir.awd.metier.IVehiculeMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.BoiteVitesse;
import ma.uir.awd.model.Carburant;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.model.CritereRecherche;
import ma.uir.awd.model.Vehicule;
import ma.uir.awd.util.Fabrique;

/**
 * Recherche multicritère des véhicules disponibles sur une période (accessible sans session).
 * Sans dates saisies, la période proposée est « demain → dans 3 jours ».
 */
public class RechercheAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IVehiculeMetier vehiculeMetier = Fabrique.vehiculeMetier();
    private final transient ICategorieMetier categorieMetier = Fabrique.categorieMetier();

    private String motCle;
    private String categorieId;
    private String carburant;
    private String boite;
    private String nbPlacesMin;
    private String prixMax;
    private String dateDebut;
    private String dateFin;

    private List<Vehicule> vehicules = Collections.emptyList();

    @Override
    public String execute() {
        if (vide(dateDebut) && vide(dateFin)) {
            dateDebut = LocalDate.now().plusDays(1).toString();
            dateFin = LocalDate.now().plusDays(3).toString();
        }
        CritereRecherche c = new CritereRecherche();
        c.setMotCle(vide(motCle) ? null : motCle.trim());
        c.setDateDebut(date(dateDebut, "dateDebut", "La date de début", true));
        c.setDateFin(date(dateFin, "dateFin", "La date de fin", true));
        Integer places = entier(nbPlacesMin, "nbPlacesMin", "Le nombre de places", false);
        c.setNbPlacesMin(places);
        BigDecimal prix = decimal(prixMax, "prixMax", "Le prix maximum", false);
        c.setPrixMax(prix);
        if (!vide(categorieId)) {
            Integer id = entier(categorieId, "categorieId", "La catégorie", false);
            c.setCategorieId(id == null ? null : id.longValue());
        }
        if (!vide(carburant)) {
            c.setCarburant(enumeration(Carburant.class, carburant, "carburant", "Le carburant"));
        }
        if (!vide(boite)) {
            c.setBoite(enumeration(BoiteVitesse.class, boite, "boite", "La boîte"));
        }
        if (hasErrors()) {
            return SUCCESS; // le formulaire s'affiche avec ses erreurs, sans résultat
        }
        try {
            vehicules = vehiculeMetier.rechercher(c);
        } catch (MetierException e) {
            erreur(e);
        }
        return SUCCESS;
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

    public List<Vehicule> getVehicules() {
        return vehicules;
    }

    public long getNbJours() {
        try {
            long n = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.parse(dateDebut), LocalDate.parse(dateFin));
            return Math.max(1, n);
        } catch (RuntimeException e) {
            return 1;
        }
    }

    public String getMotCle() { return motCle; }
    public void setMotCle(String motCle) { this.motCle = motCle; }
    public String getCategorieId() { return categorieId; }
    public void setCategorieId(String categorieId) { this.categorieId = categorieId; }
    public String getCarburant() { return carburant; }
    public void setCarburant(String carburant) { this.carburant = carburant; }
    public String getBoite() { return boite; }
    public void setBoite(String boite) { this.boite = boite; }
    public String getNbPlacesMin() { return nbPlacesMin; }
    public void setNbPlacesMin(String nbPlacesMin) { this.nbPlacesMin = nbPlacesMin; }
    public String getPrixMax() { return prixMax; }
    public void setPrixMax(String prixMax) { this.prixMax = prixMax; }
    public String getDateDebut() { return dateDebut; }
    public void setDateDebut(String dateDebut) { this.dateDebut = dateDebut; }
    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }
}
