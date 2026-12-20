package ma.uir.awd.metier.impl;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import ma.uir.awd.dao.DaoException;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.metier.IUtilisateurMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Utilisateur;

public class UtilisateurMetierImpl implements IUtilisateurMetier {

    private final IUtilisateurDao utilisateurDao;

    public UtilisateurMetierImpl(IUtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    @Override
    public List<Utilisateur> lister() {
        return utilisateurDao.findAll().stream()
                .sorted(Comparator.comparing(Utilisateur::getRole).thenComparing(Utilisateur::getNom)
                        .thenComparing(Utilisateur::getPrenom))
                .collect(Collectors.toList());
    }

    @Override
    public Utilisateur trouver(Long id) {
        return utilisateurDao.findById(id);
    }

    @Override
    public Utilisateur creer(Utilisateur u, String motDePasse) {
        valider(u, u);
        Verif.motDePasse(motDePasse, "motDePasse");
        u.setId(null);
        u.setActif(true);
        u.setCreeLe(LocalDateTime.now());
        u.setMotDePasseHash(AuthMetierImpl.hacher(motDePasse));
        return utilisateurDao.save(u);
    }

    @Override
    public Utilisateur modifier(Utilisateur donnees, String nouveauMotDePasse) {
        Utilisateur existant = Verif.trouve(utilisateurDao.findById(donnees.getId()), "Compte introuvable.");
        if (existant.getRole() != donnees.getRole()) {
            throw new ValidationException("Le rôle d'un compte ne peut pas être changé.");
        }
        valider(donnees, existant);
        existant.setNom(donnees.getNom());
        existant.setPrenom(donnees.getPrenom());
        existant.setEmail(donnees.getEmail());
        if (existant instanceof Agent) {
            ((Agent) existant).setMatricule(((Agent) donnees).getMatricule());
        } else if (existant instanceof Client) {
            Client cible = (Client) existant;
            Client source = (Client) donnees;
            cible.setTelephone(source.getTelephone());
            cible.setAdresse(source.getAdresse());
            cible.setNumeroPermis(source.getNumeroPermis());
            cible.setDateNaissance(source.getDateNaissance());
        }
        if (nouveauMotDePasse != null && !nouveauMotDePasse.isEmpty()) {
            Verif.motDePasse(nouveauMotDePasse, "motDePasse");
            existant.setMotDePasseHash(AuthMetierImpl.hacher(nouveauMotDePasse));
        }
        return utilisateurDao.update(existant);
    }

    @Override
    public void supprimer(Long id) {
        Utilisateur u = Verif.trouve(utilisateurDao.findById(id), "Compte introuvable.");
        try {
            utilisateurDao.delete(u);
        } catch (DaoException e) {
            throw new MetierException("Ce compte est lié à des réservations ou des locations : désactivez-le plutôt.", e);
        }
    }

    @Override
    public void activer(Long id, boolean actif) {
        Utilisateur u = Verif.trouve(utilisateurDao.findById(id), "Compte introuvable.");
        u.setActif(actif);
        utilisateurDao.update(u);
    }

    /** Valide les données saisies ; {@code soi} est le compte lui-même (pour l'unicité de l'e-mail). */
    private void valider(Utilisateur u, Utilisateur soi) {
        u.setNom(Verif.obligatoire(u.getNom(), "nom", "Le nom", 60));
        u.setPrenom(Verif.obligatoire(u.getPrenom(), "prenom", "Le prénom", 60));
        u.setEmail(Verif.email(u.getEmail(), "email"));
        Utilisateur meme = utilisateurDao.findByEmail(u.getEmail());
        if (meme != null && (soi.getId() == null || !meme.getId().equals(soi.getId()))) {
            throw new ValidationException("email", "Un compte existe déjà avec cet e-mail.");
        }
        if (u instanceof Agent) {
            Agent a = (Agent) u;
            a.setMatricule(Verif.obligatoire(a.getMatricule(), "matricule", "Le matricule", 20));
        } else if (u instanceof Client) {
            Client c = (Client) u;
            c.setTelephone(Verif.telephone(c.getTelephone(), "telephone"));
            c.setAdresse(Verif.facultatif(c.getAdresse(), "adresse", "L'adresse", 255));
            c.setNumeroPermis(Verif.obligatoire(c.getNumeroPermis(), "numeroPermis", "Le numéro de permis", 30));
            Verif.majeur(c.getDateNaissance(), "dateNaissance");
        }
    }
}
