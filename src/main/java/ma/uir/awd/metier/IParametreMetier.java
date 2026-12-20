package ma.uir.awd.metier;

import java.math.BigDecimal;
import ma.uir.awd.model.Parametres;

/** Paramètres globaux. Règle : taux ≥ 0 (TVA ≤ 100 %). */
public interface IParametreMetier {

    Parametres lire();

    Parametres modifier(BigDecimal tauxTva, BigDecimal tauxRetard);
}
