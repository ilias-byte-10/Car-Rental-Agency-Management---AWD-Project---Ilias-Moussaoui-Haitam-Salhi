package ma.uir.awd.metier;

import java.util.List;
import ma.uir.awd.model.Equipement;

/** Règle : libellé unique, prix journalier > 0. */
public interface IEquipementMetier {

    List<Equipement> lister();

    Equipement trouver(Long id);

    Equipement enregistrer(Equipement equipement);

    void supprimer(Long id);
}
