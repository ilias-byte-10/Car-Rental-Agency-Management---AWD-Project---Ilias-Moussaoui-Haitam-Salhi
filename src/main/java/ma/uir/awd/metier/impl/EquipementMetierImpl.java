package ma.uir.awd.metier.impl;

import java.math.RoundingMode;
import java.util.List;
import ma.uir.awd.dao.DaoException;
import ma.uir.awd.dao.IEquipementDao;
import ma.uir.awd.metier.IEquipementMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.model.Equipement;

public class EquipementMetierImpl implements IEquipementMetier {

    private final IEquipementDao equipementDao;

    public EquipementMetierImpl(IEquipementDao equipementDao) {
        this.equipementDao = equipementDao;
    }

    @Override
    public List<Equipement> lister() {
        return equipementDao.findAll();
    }

    @Override
    public Equipement trouver(Long id) {
        return equipementDao.findById(id);
    }

    @Override
    public Equipement enregistrer(Equipement donnees) {
        String libelle = Verif.obligatoire(donnees.getLibelle(), "libelle", "Le libellé", 60);
        Verif.strictementPositif(donnees.getPrixJournalier(), "prixJournalier", "Le prix journalier");
        boolean doublon = equipementDao.findAll().stream()
                .anyMatch(e -> e.getLibelle().equalsIgnoreCase(libelle) && !e.getId().equals(donnees.getId()));
        if (doublon) {
            throw new ValidationException("libelle", "Un équipement porte déjà ce libellé.");
        }
        Equipement cible = donnees.getId() == null
                ? new Equipement()
                : Verif.trouve(equipementDao.findById(donnees.getId()), "Équipement introuvable.");
        cible.setLibelle(libelle);
        cible.setPrixJournalier(donnees.getPrixJournalier().setScale(2, RoundingMode.HALF_UP));
        return cible.getId() == null ? equipementDao.save(cible) : equipementDao.update(cible);
    }

    @Override
    public void supprimer(Long id) {
        Equipement e = Verif.trouve(equipementDao.findById(id), "Équipement introuvable.");
        try {
            equipementDao.delete(e);
        } catch (DaoException ex) {
            throw new MetierException("« " + e.getLibelle() + " » figure dans des réservations : suppression impossible.", ex);
        }
    }
}
