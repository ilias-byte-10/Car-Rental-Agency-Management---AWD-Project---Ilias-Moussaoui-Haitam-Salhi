package ma.uir.awd.dao.impl;

import java.util.Locale;
import ma.uir.awd.dao.IUtilisateurDao;
import ma.uir.awd.model.Utilisateur;

public class UtilisateurDaoImpl extends GenericDaoImpl<Utilisateur, Long> implements IUtilisateurDao {

    public UtilisateurDaoImpl() {
        super(Utilisateur.class);
    }

    @Override
    public Utilisateur findByEmail(String email) {
        if (email == null) {
            return null;
        }
        return session()
                .createQuery("from Utilisateur u where lower(u.email) = :email", Utilisateur.class)
                .setParameter("email", email.trim().toLowerCase(Locale.ROOT))
                .uniqueResultOptional()
                .orElse(null);
    }
}
