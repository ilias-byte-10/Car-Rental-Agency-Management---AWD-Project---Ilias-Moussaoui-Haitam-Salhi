package ma.uir.awd.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class AccueilActionTest {

    @Test
    void executeRenvoieSuccess() {
        AccueilAction action = new AccueilAction();
        assertEquals("success", action.execute());
        assertNotNull(action.getMessage());
    }
}
