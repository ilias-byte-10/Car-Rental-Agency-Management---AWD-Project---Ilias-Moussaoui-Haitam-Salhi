package ma.uir.awd.metier;

import java.util.List;
import ma.uir.awd.model.Categorie;

/** Règle : libellé obligatoire et unique ; suppression refusée si des véhicules y sont rattachés. */
public interface ICategorieMetier {

    List<Categorie> lister();

    Categorie trouver(Long id);

    Categorie enregistrer(Categorie categorie);

    void supprimer(Long id);
}
