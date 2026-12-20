package ma.uir.awd.web;

import java.util.List;
import ma.uir.awd.metier.ICategorieMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Categorie;
import ma.uir.awd.util.Fabrique;

/** CRUD des catégories (libellé unique) : liste et formulaire sur la même page. */
public class CategorieAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient ICategorieMetier metier = Fabrique.categorieMetier();

    private Long id;
    private String libelle;
    private String description;

    /** GET categories.action[?id=…] : la liste, et le formulaire pré-rempli si id est donné. */
    @Override
    public String execute() {
        if (id != null) {
            Categorie c = metier.trouver(id);
            if (c == null) {
                id = null;
            } else {
                libelle = c.getLibelle();
                description = c.getDescription();
            }
        }
        return SUCCESS;
    }

    public String enregistrer() {
        Categorie c = new Categorie();
        c.setId(id);
        c.setLibelle(libelle);
        c.setDescription(description);
        try {
            metier.enregistrer(c);
            flash("Catégorie « " + c.getLibelle().trim() + " » enregistrée.");
            return REDIRECTION;
        } catch (MetierException e) {
            return erreur(e);
        }
    }

    public String supprimer() {
        try {
            metier.supprimer(id);
            flash("Catégorie supprimée.");
        } catch (MetierException e) {
            flashErreur(e.getMessage());
        }
        return REDIRECTION;
    }

    public List<Categorie> getCategories() {
        return metier.lister();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
