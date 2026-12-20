package ma.uir.awd.metier.impl;

import java.time.LocalDateTime;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.metier.IAuthMetier;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

public class AuthMetierImpl implements IAuthMetier {

    /** Coût BCrypt : 2^10 itérations (≈ 80 ms par hachage), le standard actuel. */
    static final int COUT_BCRYPT = 10;

    /** Hash factice pour que la vérification dure le même temps que le compte existe ou non. */
    private static final String HASH_FACTICE = BCrypt.hashpw("compte-inexistant", BCrypt.gensalt(COUT_BCRYPT));

    private final IUtilisateurDao utilisateurDao;

    public AuthMetierImpl(IUtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    @Override
    public Utilisateur authentifier(String email, String motDePasse) {
        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            throw new ValidationException("Saisissez votre e-mail et votre mot de passe.");
        }
        Utilisateur u = utilisateurDao.findByEmail(email);
        String hash = u != null ? u.getMotDePasseHash() : HASH_FACTICE;
        boolean ok = verifier(motDePasse, hash);
        if (u == null || !ok) {
            throw new ValidationException("E-mail ou mot de passe incorrect.");
        }
        if (!u.isActif()) {
            throw new ValidationException("Ce compte est désactivé. Contactez l'agence.");
        }
        return u;
    }

    @Override
    public Client inscrire(Client c, String motDePasse) {
        c.setNom(Verif.obligatoire(c.getNom(), "nom", "Le nom", 60));
        c.setPrenom(Verif.obligatoire(c.getPrenom(), "prenom", "Le prénom", 60));
        c.setEmail(Verif.email(c.getEmail(), "email"));
        c.setTelephone(Verif.telephone(c.getTelephone(), "telephone"));
        c.setAdresse(Verif.facultatif(c.getAdresse(), "adresse", "L'adresse", 255));
        c.setNumeroPermis(Verif.obligatoire(c.getNumeroPermis(), "numeroPermis", "Le numéro de permis", 30));
        Verif.majeur(c.getDateNaissance(), "dateNaissance");
        Verif.motDePasse(motDePasse, "motDePasse");
        if (utilisateurDao.findByEmail(c.getEmail()) != null) {
            throw new ValidationException("email", "Un compte existe déjà avec cet e-mail.");
        }
        c.setRole(Role.CLIENT);
        c.setActif(true);
        c.setCreeLe(LocalDateTime.now());
        c.setMotDePasseHash(hacher(motDePasse));
        utilisateurDao.save(c);
        return c;
    }

    static String hacher(String motDePasse) {
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt(COUT_BCRYPT));
    }

    private static boolean verifier(String motDePasse, String hash) {
        try {
            return BCrypt.checkpw(motDePasse, hash);
        } catch (IllegalArgumentException e) {
            return false; // hash mal formé en base
        }
    }
}
