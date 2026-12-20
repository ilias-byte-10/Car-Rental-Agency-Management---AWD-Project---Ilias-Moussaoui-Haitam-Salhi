package ma.uir.awd.metier.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.uir.awd.metier.ValidationException;
import ma.uir.awd.model.Client;
import ma.uir.awd.model.Role;
import ma.uir.awd.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

class AuthMetierImplTest {

    private Fakes.UtilisateurDao utilisateurs;
    private AuthMetierImpl auth;

    @BeforeEach
    void preparer() {
        utilisateurs = new Fakes.UtilisateurDao();
        auth = new AuthMetierImpl(utilisateurs);
    }

    private Client nouveauClient(String email) {
        Client c = new Client();
        c.setNom("Tazi");
        c.setPrenom("Omar");
        c.setEmail(email);
        c.setNumeroPermis("07/123456");
        c.setDateNaissance(LocalDate.now().minusYears(28));
        return c;
    }

    @Test
    void inscriptionStockeUnHashBCryptJamaisLeMotDePasse() {
        Client c = auth.inscrire(nouveauClient("Omar@Test.ma"), "secret123");

        assertEquals(Role.CLIENT, c.getRole());
        assertEquals("omar@test.ma", c.getEmail());
        assertNotEquals("secret123", c.getMotDePasseHash());
        assertTrue(c.getMotDePasseHash().startsWith("$2a$"));
        assertTrue(BCrypt.checkpw("secret123", c.getMotDePasseHash()));
    }

    @Test
    void authentificationAvecLeBonMotDePasse() {
        Client c = auth.inscrire(nouveauClient("omar@test.ma"), "secret123");

        Utilisateur u = auth.authentifier("OMAR@test.ma", "secret123");

        assertSame(c, u);
    }

    @Test
    void mauvaisMotDePasseOuCompteInconnuRefuses() {
        auth.inscrire(nouveauClient("omar@test.ma"), "secret123");

        assertThrows(ValidationException.class, () -> auth.authentifier("omar@test.ma", "mauvais"));
        assertThrows(ValidationException.class, () -> auth.authentifier("inconnu@test.ma", "secret123"));
    }

    @Test
    void compteDesactiveRefuse() {
        Client c = auth.inscrire(nouveauClient("omar@test.ma"), "secret123");
        c.setActif(false);

        assertThrows(ValidationException.class, () -> auth.authentifier("omar@test.ma", "secret123"));
    }

    @Test
    void emailUniqueEtClientMajeur() {
        auth.inscrire(nouveauClient("omar@test.ma"), "secret123");

        ValidationException doublon = assertThrows(ValidationException.class,
                () -> auth.inscrire(nouveauClient("omar@test.ma"), "secret123"));
        assertEquals("email", doublon.getChamp());

        Client mineur = nouveauClient("jeune@test.ma");
        mineur.setDateNaissance(LocalDate.now().minusYears(16));
        ValidationException age = assertThrows(ValidationException.class, () -> auth.inscrire(mineur, "secret123"));
        assertEquals("dateNaissance", age.getChamp());
    }

    @Test
    void motDePasseTropCourtRefuse() {
        assertThrows(ValidationException.class, () -> auth.inscrire(nouveauClient("omar@test.ma"), "123"));
    }
}
