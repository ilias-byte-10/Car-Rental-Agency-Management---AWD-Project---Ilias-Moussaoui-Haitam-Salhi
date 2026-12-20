package ma.uir.awd.metier;

import java.util.List;
import ma.uir.awd.model.Facture;
import ma.uir.awd.model.Location;

/** Calcul de la facture : jours, options, retard, TVA (slide 17). */
public interface IFacturationMetier {

    /** Calcule (sans l'enregistrer) la facture d'une location retournée, au taux de TVA du jour. */
    Facture calculer(Location location);

    List<Facture> facturesDe(Long clientId);

    Facture trouver(Long id);
}
