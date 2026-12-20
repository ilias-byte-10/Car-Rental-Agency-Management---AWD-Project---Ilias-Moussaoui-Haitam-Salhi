package ma.uir.awd.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Critères de recherche d'un véhicule (pas une entité). Partagé par web → métier → DAO.
 * Tous les champs sont facultatifs ; si les deux dates sont renseignées, seuls les véhicules
 * libres sur la période sont renvoyés.
 */
public class CritereRecherche implements Serializable {

    private static final long serialVersionUID = 1L;

    private String motCle;
    private Long categorieId;
    private Carburant carburant;
    private BoiteVitesse boite;
    private Integer nbPlacesMin;
    private BigDecimal prixMax;
    private LocalDate dateDebut;
    private LocalDate dateFin;

    public boolean avecPeriode() {
        return dateDebut != null && dateFin != null;
    }

    public String getMotCle() { return motCle; }
    public void setMotCle(String motCle) { this.motCle = motCle; }
    public Long getCategorieId() { return categorieId; }
    public void setCategorieId(Long categorieId) { this.categorieId = categorieId; }
    public Carburant getCarburant() { return carburant; }
    public void setCarburant(Carburant carburant) { this.carburant = carburant; }
    public BoiteVitesse getBoite() { return boite; }
    public void setBoite(BoiteVitesse boite) { this.boite = boite; }
    public Integer getNbPlacesMin() { return nbPlacesMin; }
    public void setNbPlacesMin(Integer nbPlacesMin) { this.nbPlacesMin = nbPlacesMin; }
    public BigDecimal getPrixMax() { return prixMax; }
    public void setPrixMax(BigDecimal prixMax) { this.prixMax = prixMax; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
}
