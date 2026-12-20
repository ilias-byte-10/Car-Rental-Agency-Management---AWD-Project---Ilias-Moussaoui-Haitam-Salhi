package ma.uir.awd.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/** La facture fige le taux de TVA du jour : changer les paramètres ne modifie pas les anciennes factures. */
@Entity
@Table(name = "facture")
public class Facture implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false)
    private LocalDate dateEmission;

    @Column(nullable = false)
    private int nbJours;

    @Column(nullable = false)
    private int joursRetard;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montantLocation;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montantOptions;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal penalites;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montantHT;

    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal tauxTva;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montantTva;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montantTTC;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false, unique = true)
    private Location location;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getDateEmission() { return dateEmission; }
    public void setDateEmission(LocalDate dateEmission) { this.dateEmission = dateEmission; }
    public int getNbJours() { return nbJours; }
    public void setNbJours(int nbJours) { this.nbJours = nbJours; }
    public int getJoursRetard() { return joursRetard; }
    public void setJoursRetard(int joursRetard) { this.joursRetard = joursRetard; }
    public BigDecimal getMontantLocation() { return montantLocation; }
    public void setMontantLocation(BigDecimal montantLocation) { this.montantLocation = montantLocation; }
    public BigDecimal getMontantOptions() { return montantOptions; }
    public void setMontantOptions(BigDecimal montantOptions) { this.montantOptions = montantOptions; }
    public BigDecimal getPenalites() { return penalites; }
    public void setPenalites(BigDecimal penalites) { this.penalites = penalites; }
    public BigDecimal getMontantHT() { return montantHT; }
    public void setMontantHT(BigDecimal montantHT) { this.montantHT = montantHT; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
    public BigDecimal getMontantTva() { return montantTva; }
    public void setMontantTva(BigDecimal montantTva) { this.montantTva = montantTva; }
    public BigDecimal getMontantTTC() { return montantTTC; }
    public void setMontantTTC(BigDecimal montantTTC) { this.montantTTC = montantTTC; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
}
