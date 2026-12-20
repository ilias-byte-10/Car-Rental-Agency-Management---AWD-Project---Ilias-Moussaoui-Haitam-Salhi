package ma.uir.awd.web;

import java.time.LocalDate;
import java.util.List;
import ma.uir.awd.metier.IUtilisateurMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Administrateur;
import ma.uir.awd.model.Agent;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;
import ma.uir.awd.util.Fabrique;

/** CRUD des comptes par l'administrateur (e-mail unique, mot de passe haché BCrypt, activation). */
public class UtilisateurAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IUtilisateurMetier metier = Fabrique.utilisateurMetier();

    private Long id;
    private String role;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private String matricule;
    private String telephone;
    private String adresse;
    private String numeroPermis;
    private String dateNaissance;
    private boolean actif;

    public String lister() {
        return SUCCESS;
    }

    /** GET utilisateur.action[?id=…][&role=AGENT]. */
    public String formulaire() {
        if (id != null) {
            Utilisateur u = metier.trouver(id);
            if (u == null) {
                flashErreur("Compte introuvable.");
                return REDIRECTION;
            }
            role = u.getRole().name();
            nom = u.getNom();
            prenom = u.getPrenom();
            email = u.getEmail();
            if (u instanceof Agent) {
                matricule = ((Agent) u).getMatricule();
            } else if (u instanceof Client) {
                Client c = (Client) u;
                telephone = c.getTelephone();
                adresse = c.getAdresse();
                numeroPermis = c.getNumeroPermis();
                dateNaissance = c.getDateNaissance() == null ? null : c.getDateNaissance().toString();
            }
        } else if (vide(role)) {
            role = Role.AGENT.name();
        }
        return SUCCESS;
    }

    /** POST enregistrerUtilisateur.action : création (mot de passe obligatoire) ou modification. */
    public String enregistrer() {
        Role r = enumeration(Role.class, role, "role", "Le rôle");
        LocalDate naissance = r == Role.CLIENT ? date(dateNaissance, "dateNaissance", "La date de naissance", true) : null;
        if (id == null && vide(motDePasse)) {
            addFieldError("motDePasse", "Le mot de passe est obligatoire pour un nouveau compte.");
        }
        if (hasErrors()) {
            return INPUT;
        }
        Utilisateur u;
        if (r == Role.AGENT) {
            Agent a = new Agent();
            a.setMatricule(matricule);
            u = a;
        } else if (r == Role.CLIENT) {
            Client c = new Client();
            c.setTelephone(telephone);
            c.setAdresse(adresse);
            c.setNumeroPermis(numeroPermis);
            c.setDateNaissance(naissance);
            u = c;
        } else {
            u = new Administrateur();
        }
        u.setId(id);
        u.setRole(r);
        u.setNom(nom);
        u.setPrenom(prenom);
        u.setEmail(email);
        try {
            if (id == null) {
                metier.creer(u, motDePasse);
                flash("Compte " + email + " créé.");
            } else {
                metier.modifier(u, motDePasse);
                flash("Compte " + email + " modifié.");
            }
            return REDIRECTION;
        } catch (MetierException e) {
            return erreur(e);
        }
    }

    /** POST activerUtilisateur.action?id=…&actif=true|false. */
    public String activer() {
        if (id != null && id.equals(utilisateurId()) && !actif) {
            flashErreur("Vous ne pouvez pas désactiver votre propre compte.");
            return REDIRECTION;
        }
        try {
            metier.activer(id, actif);
            flash(actif ? "Compte activé." : "Compte désactivé : il ne peut plus se connecter.");
        } catch (MetierException e) {
            flashErreur(e.getMessage());
        }
        return REDIRECTION;
    }

    /** POST supprimerUtilisateur.action : refusé si le compte a un historique (le désactiver). */
    public String supprimer() {
        if (id != null && id.equals(utilisateurId())) {
            flashErreur("Vous ne pouvez pas supprimer votre propre compte.");
            return REDIRECTION;
        }
        try {
            metier.supprimer(id);
            flash("Compte supprimé.");
        } catch (MetierException e) {
            flashErreur(e.getMessage());
        }
        return REDIRECTION;
    }

    public List<Utilisateur> getUtilisateurs() {
        return metier.lister();
    }

    public Role[] getRoles() {
        return Role.values();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getNumeroPermis() { return numeroPermis; }
    public void setNumeroPermis(String numeroPermis) { this.numeroPermis = numeroPermis; }
    public String getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(String dateNaissance) { this.dateNaissance = dateNaissance; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
