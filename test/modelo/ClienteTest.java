package modelo;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClienteTest {

    @Test
    public void testGettersAndSetters() {
        Cliente cliente = new Cliente();
        cliente.setId(1);
        cliente.setDni("12345678");
        cliente.setNombre("Test Client");
        cliente.setTelefono("987654321");
        cliente.setDireccion("Test Address");

        assertEquals(1, cliente.getId());
        assertEquals("12345678", cliente.getDni());
        assertEquals("Test Client", cliente.getNombre());
        assertEquals("987654321", cliente.getTelefono());
        assertEquals("Test Address", cliente.getDireccion());
    }
}
