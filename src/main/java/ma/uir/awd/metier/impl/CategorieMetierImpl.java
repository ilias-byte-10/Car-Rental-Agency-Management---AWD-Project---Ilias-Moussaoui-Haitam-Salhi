package ma.uir.awd.metier.impl;

import java.util.List;
import ma.uir.awd.dao.ICategorieDao;
import ma.uir.awd.metier.ICategorieMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.model.Categorie;

public class CategorieMetierImpl implements ICategorieMetier {

    private final ICategorieDao categorieDao;

    public CategorieMetierImpl(ICategorieDao categorieDao) {
        this.categorieDao = categorieDao;
    }

    @Override
    public List<Categorie> lister() {
        return categorieDao.findAll();
    }

    @Override
    public Categorie trouver(Long id) {
        return categorieDao.findById(id);
    }

    @Override
    public Categorie enregistrer(Categorie donnees) {
        String libelle = Verif.obligatoire(donnees.getLibelle(), "libelle", "Le libellé", 60);
        String description = Verif.facultatif(donnees.getDescription(), "description", "La description", 255);
        boolean doublon = categorieDao.findAll().stream()
                .anyMatch(c -> c.getLibelle().equalsIgnoreCase(libelle) && !c.getId().equals(donnees.getId()));
        if (doublon) {
            throw new ValidationException("libelle", "Une catégorie porte déjà ce libellé.");
        }
        Categorie cible = donnees.getId() == null
                ? new Categorie()
                : Verif.trouve(categorieDao.findById(donnees.getId()), "Catégorie introuvable.");
        cible.setLibelle(libelle);
        cible.setDescription(description);
        return cible.getId() == null ? categorieDao.save(cible) : categorieDao.update(cible);
    }

    @Override
    public void supprimer(Long id) {
        Categorie c = Verif.trouve(categorieDao.findById(id), "Catégorie introuvable.");
        if (!c.getVehicules().isEmpty()) {
            throw new MetierException("Impossible de supprimer « " + c.getLibelle() + " » : "
                    + c.getVehicules().size() + " véhicule(s) y sont rattachés.");
        }
        categorieDao.delete(c);
    }
}
