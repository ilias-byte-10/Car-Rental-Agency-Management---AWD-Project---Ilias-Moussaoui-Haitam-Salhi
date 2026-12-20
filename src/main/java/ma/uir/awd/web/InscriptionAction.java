package ma.uir.awd.web;

import java.time.LocalDate;
import ma.uir.awd.metier.IAuthMetier;
import ma.uir.awd.metier.MetierException;
import ma.uir.awd.model.Client;
import ma.uir.awd.util.Fabrique;

/** Création d'un compte client (cas d'utilisation accessible sans session). */
public class InscriptionAction extends ActionBase {

    private static final long serialVersionUID = 1L;

    private final transient IAuthMetier authMetier = Fabrique.authMetier();

    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String adresse;
    private String numeroPermis;
    private String dateNaissance;
    private String motDePasse;
    private String confirmation;
    private String cible;

    @Override
    public String execute() {
        return SUCCESS;
    }

    /** POST inscrire : validation serveur complète, puis connexion automatique. */
    public String inscrire() {
        LocalDate naissance = date(dateNaissance, "dateNaissance", "La date de naissance", true);
        if (vide(motDePasse)) {
            addFieldError("motDePasse", "Le mot de passe est obligatoire.");
        } else if (!motDePasse.equals(confirmation)) {
            addFieldError("confirmation", "Les deux mots de passe ne correspondent pas.");
        }
        if (hasErrors()) {
            return INPUT;
        }
        Client c = new Client();
        c.setNom(nom);
        c.setPrenom(prenom);
        c.setEmail(email);
        c.setTelephone(telephone);
        c.setAdresse(adresse);
        c.setNumeroPermis(numeroPermis);
        c.setDateNaissance(naissance);
        try {
            authMetier.inscrire(c, motDePasse);
        } catch (MetierException e) {
            return erreur(e);
        }
        String demandee = (String) session.get(RoleInterceptor.APRES_CONNEXION);
        session.remove(RoleInterceptor.APRES_CONNEXION);
        session.put(UtilisateurSession.CLE, new UtilisateurSession(c));
        flash("Compte créé : bienvenue, " + c.getNomComplet() + " ! Vous pouvez réserver.");
        cible = demandee != null && demandee.startsWith("/") && !demandee.startsWith("//") ? demandee : "/recherche";
        return REDIRECTION;
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getNumeroPermis() { return numeroPermis; }
    public void setNumeroPermis(String numeroPermis) { this.numeroPermis = numeroPermis; }
    public String getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(String dateNaissance) { this.dateNaissance = dateNaissance; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public void setConfirmation(String confirmation) { this.confirmation = confirmation; }
    public String getCible() { return cible; }
}
