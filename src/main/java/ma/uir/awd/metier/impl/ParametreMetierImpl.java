package ma.uir.awd.metier.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import ma.uir.awd.dao.IParametresDao;
import ma.uir.awd.metier.IParametreMetier;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.model.Parametres;

public class ParametreMetierImpl implements IParametreMetier {

    private final IParametresDao parametresDao;

    public ParametreMetierImpl(IParametresDao parametresDao) {
        this.parametresDao = parametresDao;
    }

    /** TVA 20 %, pénalité de 1,5 × le tarif journalier par jour de retard. */
    static Parametres parDefaut() {
        return new Parametres(new BigDecimal("0.2000"), new BigDecimal("1.50"));
    }

    @Override
    public Parametres lire() {
        Parametres p = parametresDao.getParametres();
        if (p == null) {
            p = parametresDao.save(parDefaut());
        }
        return p;
    }

    @Override
    public Parametres modifier(BigDecimal tauxTva, BigDecimal tauxRetard) {
        Verif.positifOuNul(tauxTva, "tauxTva", "Le taux de TVA");
        Verif.positifOuNul(tauxRetard, "tauxRetard", "Le taux de pénalité");
        if (tauxTva.compareTo(BigDecimal.ONE) > 0) {
            throw new ValidationException("tauxTva", "Le taux de TVA ne peut pas dépasser 100 %.");
        }
        if (tauxRetard.compareTo(BigDecimal.TEN) > 0) {
            throw new ValidationException("tauxRetard", "Le taux de pénalité ne peut pas dépasser 10 × le tarif journalier.");
        }
        Parametres p = lire();
        p.setTauxTva(tauxTva.setScale(4, RoundingMode.HALF_UP));
        p.setTauxRetard(tauxRetard.setScale(2, RoundingMode.HALF_UP));
        return parametresDao.update(p);
    }
}
