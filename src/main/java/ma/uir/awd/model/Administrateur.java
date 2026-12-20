package ma.uir.awd.model;

import javax.persistence.Entity;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;

/** Pas d'attribut propre : la table administrateur ne contient que la clé (PK = FK vers utilisateur). */
@Entity
@Table(name = "administrateur")
@PrimaryKeyJoinColumn(name = "id")
public class Administrateur extends Utilisateur {

    private static final long serialVersionUID = 1L;

    public Administrateur() {
        super(Role.ADMIN);
    }
}
