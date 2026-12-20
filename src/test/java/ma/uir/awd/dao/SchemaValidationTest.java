package ma.uir.awd.dao;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.Map;
import ma.uir.awd.util.HibernateUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

/**
 * hbm2ddl.auto = validate sur la vraie base car_rental : prouve que les 13 entités collent
 * exactement à sql/schema.sql. Ignoré si la base n'a pas encore été importée.
 */
class SchemaValidationTest {

    @AfterAll
    static void fermer() {
        HibernateUtil.fermer();
    }

    @Test
    void leMappingCorrespondASchemaSql() {
        assumeTrue(BaseMySql.serveurDisponible(), "MySQL injoignable");
        assumeTrue(BaseMySql.tableExiste("car_rental", "utilisateur"), "sql/schema.sql pas encore importé");
        HibernateUtil.configurer(Map.of(
                "hibernate.connection.url", BaseMySql.url("car_rental"),
                "hibernate.connection.username", BaseMySql.UTILISATEUR,
                "hibernate.connection.password", BaseMySql.MOT_DE_PASSE,
                "hibernate.hbm2ddl.auto", "validate"));
        assertDoesNotThrow(HibernateUtil::getSessionFactory);
    }
}
