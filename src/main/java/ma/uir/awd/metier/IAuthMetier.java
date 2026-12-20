package ma.uir.awd.metier;

import ma.uir.awd.model.Client;
import ma.uir.awd.model.Utilisateur;

/** Authentification et inscription. Mots de passe hachés avec BCrypt (hashpw / checkpw), jamais stockés en clair. */
public interface IAuthMetier {

    Utilisateur authentifier(String email, String motDePasse);

    Client inscrire(Client client, String motDePasse);
}
