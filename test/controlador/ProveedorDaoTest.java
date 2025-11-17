package controlador;

import modelo.Proveedor;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

public class ProveedorDaoTest {

    private static ProveedorDao proveedorDao;
    private static Connection con;
    private Proveedor proPrueba;

    @BeforeClass
    public static void setUpClass() {
        try {
            // Se establece la conexión una vez para toda la clase de prueba
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/libremarket?serverTimezone=UTC", "root", "root");
            proveedorDao = new ProveedorDao();
        } catch (SQLException e) {
            System.out.println("Error en la conexión: " + e.toString());
            fail("No se pudo conectar a la base de datos para las pruebas.");
        }
    }

    @AfterClass
    public static void tearDownClass() {
        try {
            // Se cierra la conexión al finalizar todas las pruebas
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar la conexión: " + e.toString());
        }
    }

    @Before
    public void setUp() {
        // Este método se ejecuta ANTES de cada @Test
        // 1. Creamos un proveedor de prueba
        proPrueba = new Proveedor();
        proPrueba.setRuc("12345678901");
        proPrueba.setNombre("Proveedor de Prueba");
        proPrueba.setTelefono("987654321");
        proPrueba.setDireccion("Direccion de Prueba");

        // 2. Lo insertamos en la BD para tener un estado conocido
        proveedorDao.RegistrarProveedor(proPrueba);

        // 3. Obtenemos el ID generado por la BD para poder limpiarlo después
        Proveedor registrado = proveedorDao.BuscarProveedor(proPrueba.getRuc());
        assertNotNull("Fallo en la configuración: el proveedor de prueba no se pudo registrar.", registrado);
        proPrueba.setId(registrado.getId());
    }

    @After
    public void tearDown() {
        // Este método se ejecuta DESPUÉS de cada @Test
        // Limpiamos el proveedor de prueba para no afectar a otras pruebas
        if (proPrueba != null && proPrueba.getId() != 0) {
            proveedorDao.EliminarProveedor(proPrueba.getId());
        }
    }

    @Test
    public void testRegistrarProveedor() {
        System.out.println("Prueba de Registrar Proveedor");
        // Usamos un proveedor diferente al de setUp para probar el registro de forma aislada
        Proveedor nuevoPro = new Proveedor();
        nuevoPro.setRuc("99988877766");
        nuevoPro.setNombre("Proveedor Temporal");
        nuevoPro.setTelefono("111222333");
        nuevoPro.setDireccion("Direccion Temporal");

        assertTrue("El registro del nuevo proveedor debería devolver true", proveedorDao.RegistrarProveedor(nuevoPro));

        // Verificamos que se haya creado
        Proveedor registrado = proveedorDao.BuscarProveedor(nuevoPro.getRuc());
        assertNotNull("El proveedor registrado no debería ser nulo", registrado);
        assertEquals("El nombre no coincide", "Proveedor Temporal", registrado.getNombre());

        // Limpiamos este proveedor específico para no afectar otros tests
        proveedorDao.EliminarProveedor(registrado.getId());
    }

    @Test
    public void testBuscarProveedor() {
        System.out.println("Prueba de Buscar Proveedor");
        Proveedor proBuscado = proveedorDao.BuscarProveedor(proPrueba.getRuc());
        assertNotNull("No se encontró el proveedor de prueba", proBuscado);
        assertEquals("El RUC del proveedor no coincide", "12345678901", proBuscado.getRuc());
        assertEquals("El nombre del proveedor no coincide", "Proveedor de Prueba", proBuscado.getNombre());
    }

    @Test
    public void testListarProveedor() {
        System.out.println("Prueba de Listar Proveedores");
        List<Proveedor> lista = proveedorDao.ListarProveedor();
        assertNotNull("La lista de proveedores es nula", lista);
        // Verificamos que el proveedor de prueba esté en la lista
        assertTrue("La lista de proveedores debería contener el de prueba",
                lista.stream().anyMatch(p -> p.getRuc().equals(proPrueba.getRuc())));
    }

    @Test
    public void testModificarProveedor() {
        System.out.println("Prueba de Modificar Proveedor");
        // El proveedor proPrueba ya existe gracias a setUp
        proPrueba.setNombre("Proveedor Modificado");
        proPrueba.setTelefono("111222333");
        
        assertTrue("La modificación del proveedor debería devolver true", proveedorDao.ModificarProveedor(proPrueba));

        Proveedor proModificado = proveedorDao.BuscarProveedor(proPrueba.getRuc());
        assertNotNull("No se encontró el proveedor modificado", proModificado);
        assertEquals("El nombre del proveedor no se modificó correctamente", "Proveedor Modificado", proModificado.getNombre());
        assertEquals("El teléfono del proveedor no se modificó correctamente", "111222333", proModificado.getTelefono());
    }

    @Test
    public void testEliminarProveedor() {
        System.out.println("Prueba de Eliminar Proveedor");
        // El proveedor proPrueba ya existe gracias a setUp
        int idParaEliminar = proPrueba.getId();
        
        assertTrue("La eliminación del proveedor debería devolver true", proveedorDao.EliminarProveedor(idParaEliminar));

        Proveedor proEliminado = proveedorDao.BuscarProveedor(proPrueba.getRuc());
        assertNull("El proveedor no se eliminó correctamente", proEliminado);
        
        // Evitamos que tearDown intente borrarlo de nuevo innecesariamente
        proPrueba.setId(0); 
    }
}
