package ma.emsi.tp32.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClientModelTest {

    @Test
    void exposesConstructorValues() {
        Client client = new Client("Mohamed", "Dani", "mohameddani993@gmail.com");

        assertNull(client.getId());
        assertEquals("Mohamed", client.getFirstName());
        assertEquals("Dani", client.getLastName());
        assertEquals("mohameddani993@gmail.com", client.getEmail());
    }
}
