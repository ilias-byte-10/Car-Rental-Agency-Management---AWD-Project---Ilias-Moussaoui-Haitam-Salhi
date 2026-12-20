package ma.uir.awd.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/** Trace d'un entraînement : métriques + chemin du fichier .ser. Une seule ligne active. */
@Entity
@Table(name = "modele_ml")
public class ModeleML implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String tache;

    @Column(nullable = false, length = 80)
    private String algorithme;

    @Column(nullable = false)
    private LocalDateTime entraineLe;

    @Column(nullable = false)
    private double f1Modele;

    @Column(nullable = false)
    private double f1Baseline;

    @Column(nullable = false)
    private double accuracy;

    @Column(nullable = false)
    private int nbTrain;

    @Column(nullable = false)
    private int nbTest;

    @Column(nullable = false, length = 255)
    private String cheminFichier;

    @Column(nullable = false)
    private boolean actif;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTache() { return tache; }
    public void setTache(String tache) { this.tache = tache; }
    public String getAlgorithme() { return algorithme; }
    public void setAlgorithme(String algorithme) { this.algorithme = algorithme; }
    public LocalDateTime getEntraineLe() { return entraineLe; }
    public void setEntraineLe(LocalDateTime entraineLe) { this.entraineLe = entraineLe; }
    public double getF1Modele() { return f1Modele; }
    public void setF1Modele(double f1Modele) { this.f1Modele = f1Modele; }
    public double getF1Baseline() { return f1Baseline; }
    public void setF1Baseline(double f1Baseline) { this.f1Baseline = f1Baseline; }
    public double getAccuracy() { return accuracy; }
    public void setAccuracy(double accuracy) { this.accuracy = accuracy; }
    public int getNbTrain() { return nbTrain; }
    public void setNbTrain(int nbTrain) { this.nbTrain = nbTrain; }
    public int getNbTest() { return nbTest; }
    public void setNbTest(int nbTest) { this.nbTest = nbTest; }
    public String getCheminFichier() { return cheminFichier; }
    public void setCheminFichier(String cheminFichier) { this.cheminFichier = cheminFichier; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
