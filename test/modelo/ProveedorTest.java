package modelo;

import org.junit.Test;
import static org.junit.Assert.*;

public class ProveedorTest {

    @Test
    public void testGettersAndSetters() {
        Proveedor proveedor = new Proveedor();
        proveedor.setId(1);
        proveedor.setRuc("12345678901");
        proveedor.setNombre("Test Proveedor");
        proveedor.setTelefono("987654321");
        proveedor.setDireccion("Test Address");

        assertEquals(1, proveedor.getId());
        assertEquals("12345678901", proveedor.getRuc());
        assertEquals("Test Proveedor", proveedor.getNombre());
        assertEquals("987654321", proveedor.getTelefono());
        assertEquals("Test Address", proveedor.getDireccion());
    }
}
