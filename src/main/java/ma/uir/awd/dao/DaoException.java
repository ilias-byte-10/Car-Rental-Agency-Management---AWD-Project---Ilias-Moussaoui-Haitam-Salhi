package ma.uir.awd.dao;

/**
 * Erreur technique de persistance (contrainte violée, base injoignable…).
 * Le métier la traduit en message compréhensible ; il ne voit jamais les exceptions Hibernate.
 */
public class DaoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
