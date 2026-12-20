package ma.uir.awd.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/** Carburant en % du réservoir. Tant que la location est EN_COURS, les champs de retour restent vides. */
@Entity
@Table(name = "location")
public class Location implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dateDepart;

    @Column(nullable = false)
    private LocalDate dateRetourPrevue;

    private LocalDate dateRetourReelle;

    @Column(nullable = false)
    private int kmDepart;

    private Integer kmRetour;

    @Column(nullable = false)
    private int carburantDepart;

    private Integer carburantRetour;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatutLocation statut = StatutLocation.EN_COURS;

    /** Une réservation devient au plus une location (FK unique). */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    /** Côté inverse : la FK est dans facture.location_id. */
    @OneToOne(mappedBy = "location", fetch = FetchType.LAZY)
    private Facture facture;

    /** « En retard » = EN_COURS et aujourd'hui > dateRetourPrevue (calculé, jamais stocké). */
    public boolean isEnRetard() {
        return statut == StatutLocation.EN_COURS && LocalDate.now().isAfter(dateRetourPrevue);
    }

    /** Nombre de jours de retard à ce jour (0 si pas en retard). */
    public long getJoursRetard() {
        return isEnRetard() ? ChronoUnit.DAYS.between(dateRetourPrevue, LocalDate.now()) : 0;
    }

    /** Cible du modèle ML : vrai si la location s'est terminée après la date prévue. */
    public boolean isTermineeEnRetard() {
        return dateRetourReelle != null && dateRetourReelle.isAfter(dateRetourPrevue);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDateDepart() { return dateDepart; }
    public void setDateDepart(LocalDate dateDepart) { this.dateDepart = dateDepart; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }
    public LocalDate getDateRetourReelle() { return dateRetourReelle; }
    public void setDateRetourReelle(LocalDate dateRetourReelle) { this.dateRetourReelle = dateRetourReelle; }
    public int getKmDepart() { return kmDepart; }
    public void setKmDepart(int kmDepart) { this.kmDepart = kmDepart; }
    public Integer getKmRetour() { return kmRetour; }
    public void setKmRetour(Integer kmRetour) { this.kmRetour = kmRetour; }
    public int getCarburantDepart() { return carburantDepart; }
    public void setCarburantDepart(int carburantDepart) { this.carburantDepart = carburantDepart; }
    public Integer getCarburantRetour() { return carburantRetour; }
    public void setCarburantRetour(Integer carburantRetour) { this.carburantRetour = carburantRetour; }
    public StatutLocation getStatut() { return statut; }
    public void setStatut(StatutLocation statut) { this.statut = statut; }
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public Agent getAgent() { return agent; }
    public void setAgent(Agent agent) { this.agent = agent; }
    public Facture getFacture() { return facture; }
    public void setFacture(Facture facture) { this.facture = facture; }
}
