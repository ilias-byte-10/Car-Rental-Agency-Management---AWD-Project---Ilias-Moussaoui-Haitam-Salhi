package ma.uir.awd.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;

@Entity
@Table(name = "agent")
@PrimaryKeyJoinColumn(name = "id")
public class Agent extends Utilisateur {

    private static final long serialVersionUID = 1L;

    @Column(unique = true, length = 20)
    private String matricule;

    public Agent() {
        super(Role.AGENT);
    }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
}
