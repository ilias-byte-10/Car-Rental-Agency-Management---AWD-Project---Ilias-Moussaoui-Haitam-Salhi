package ma.uir.awd.metier.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;
import java.util.regex.Pattern;
import ma.uir.awd.metier.ValidationException;

/** Petites vérifications partagées par les implémentations métier. Lèvent ValidationException. */
final class Verif {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEPHONE = Pattern.compile("^\\+?[0-9 .-]{8,20}$");

    static final int MDP_LONGUEUR_MIN = 6;

    private Verif() {
    }

    static String obligatoire(String valeur, String champ, String libelle, int longueurMax) {
        if (valeur == null || valeur.isBlank()) {
            throw new ValidationException(champ, libelle + " est obligatoire.");
        }
        String nettoye = valeur.trim();
        if (nettoye.length() > longueurMax) {
            throw new ValidationException(champ, libelle + " : " + longueurMax + " caractères maximum.");
        }
        return nettoye;
    }

    static String facultatif(String valeur, String champ, String libelle, int longueurMax) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        return obligatoire(valeur, champ, libelle, longueurMax);
    }

    static String email(String valeur, String champ) {
        String email = obligatoire(valeur, champ, "L'e-mail", 120).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches()) {
            throw new ValidationException(champ, "L'e-mail n'est pas valide.");
        }
        return email;
    }

    static String telephone(String valeur, String champ) {
        String tel = facultatif(valeur, champ, "Le téléphone", 20);
        if (tel != null && !TELEPHONE.matcher(tel).matches()) {
            throw new ValidationException(champ, "Le téléphone n'est pas valide.");
        }
        return tel;
    }

    static void motDePasse(String mdp, String champ) {
        if (mdp == null || mdp.length() < MDP_LONGUEUR_MIN) {
            throw new ValidationException(champ,
                    "Le mot de passe doit contenir au moins " + MDP_LONGUEUR_MIN + " caractères.");
        }
        if (mdp.length() > 72) {
            throw new ValidationException(champ, "Le mot de passe est trop long (72 caractères maximum).");
        }
    }

    static void majeur(LocalDate dateNaissance, String champ) {
        if (dateNaissance == null) {
            throw new ValidationException(champ, "La date de naissance est obligatoire.");
        }
        int age = Period.between(dateNaissance, LocalDate.now()).getYears();
        if (age < 18) {
            throw new ValidationException(champ, "Il faut avoir au moins 18 ans pour louer un véhicule.");
        }
        if (age > 100) {
            throw new ValidationException(champ, "La date de naissance n'est pas valide.");
        }
    }

    static void strictementPositif(BigDecimal valeur, String champ, String libelle) {
        if (valeur == null || valeur.signum() <= 0) {
            throw new ValidationException(champ, libelle + " doit être strictement positif.");
        }
    }

    static void positifOuNul(BigDecimal valeur, String champ, String libelle) {
        if (valeur == null || valeur.signum() < 0) {
            throw new ValidationException(champ, libelle + " doit être positif ou nul.");
        }
    }

    static void pourcentage(int valeur, String champ, String libelle) {
        if (valeur < 0 || valeur > 100) {
            throw new ValidationException(champ, libelle + " doit être compris entre 0 et 100 %.");
        }
    }

    static <T> T trouve(T entite, String message) {
        if (entite == null) {
            throw new ValidationException(message);
        }
        return entite;
    }
}
