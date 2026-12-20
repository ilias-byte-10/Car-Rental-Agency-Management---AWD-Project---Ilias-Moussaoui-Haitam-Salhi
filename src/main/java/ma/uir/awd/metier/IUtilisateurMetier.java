package ma.uir.awd.metier;

import java.util.List;
import ma.uir.awd.model.Utilisateur;

/** CRUD des comptes (administrateur). Règle : e-mail unique. */
public interface IUtilisateurMetier {

    List<Utilisateur> lister();

    Utilisateur trouver(Long id);

    Utilisateur creer(Utilisateur utilisateur, String motDePasse);

    /** {@code donnees} porte l'id du compte et ses nouvelles valeurs ; mot de passe inchangé si vide. */
    Utilisateur modifier(Utilisateur donnees, String nouveauMotDePasse);

    void supprimer(Long id);

    void activer(Long id, boolean actif);
}
