package ma.uir.awd.model;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/** Paramètres globaux (une seule ligne) : TVA (0.20 = 20 %) et taux de pénalité de retard (× tarif journalier). */
@Entity
@Table(name = "parametres")
public class Parametres implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal tauxTva;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxRetard;

    public Parametres() {
    }

    public Parametres(BigDecimal tauxTva, BigDecimal tauxRetard) {
        this.tauxTva = tauxTva;
        this.tauxRetard = tauxRetard;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
    public BigDecimal getTauxRetard() { return tauxRetard; }
    public void setTauxRetard(BigDecimal tauxRetard) { this.tauxRetard = tauxRetard; }
}
