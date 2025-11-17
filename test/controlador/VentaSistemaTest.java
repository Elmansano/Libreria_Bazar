package controlador;

import controlador.ClienteDao;
import controlador.ProductosDao;
import controlador.VentaDao;
import modelo.Cliente;
import modelo.Detalle;
import modelo.Productos;
import modelo.Venta;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.sql.Date; // Importar java.sql.Date explícitamente

public class VentaSistemaTest {

    private ClienteDao clienteDao;
    private ProductosDao productosDao;
    private VentaDao ventaDao;

    private String nombreCliente = "Maria";
    private String nombreProducto = "lapiz mongol";
    private int cantidadComprada = 2;
    private String vendedor = "TestUser";

    @Before
    public void setUp() {
        clienteDao = new ClienteDao();
        productosDao = new ProductosDao();
        ventaDao = new VentaDao();
        System.out.println("\n--- Configuración de la prueba de venta ---");
    }

    @Test
    public void testRealizarVentaCompleta() {
        System.out.println("--- INICIANDO PRUEBA DE SISTEMA DE VENTA (JUnit) ---");

        // 1. Buscar Cliente
        System.out.println("PASO 1: Buscando cliente '" + nombreCliente + "'...");
        List<Cliente> clientesEncontrados = clienteDao.BuscarClientesPorNombre(nombreCliente);
        assertFalse("ERROR: No se encontró al cliente '" + nombreCliente + "'. Abortando prueba.", clientesEncontrados.isEmpty());
        Cliente cliente = clientesEncontrados.get(0); // Tomamos el primer resultado
        assertNotNull("ERROR: El objeto cliente es nulo.", cliente);
        System.out.println("Cliente encontrado: ID=" + cliente.getId() + ", Nombre=" + cliente.getNombre());

        // 2. Buscar Producto y verificar stock inicial
        System.out.println("\nPASO 2: Buscando producto '" + nombreProducto + "'...");
        Productos producto = productosDao.buscarPorNombreExacto(nombreProducto);
        assertNotNull("ERROR: No se encontró el producto '" + nombreProducto + "'. Abortando prueba.", producto);
        System.out.println("Producto encontrado: ID=" + producto.getId() + ", Nombre=" + producto.getNombre() + ", Stock Inicial=" + producto.getStock());

        int stockInicial = producto.getStock();
        assertTrue("ERROR: Stock insuficiente. Stock actual: " + stockInicial + ", Cantidad requerida: " + cantidadComprada, stockInicial >= cantidadComprada);

        // 3. Registrar la Venta (Cabecera)
        System.out.println("\nPASO 3: Registrando la venta...");
        Venta venta = new Venta();
        venta.setCliente(cliente.getId());
        venta.setVendedor(vendedor);
        double totalVenta = producto.getPrecio() * cantidadComprada;
        venta.setTotal(totalVenta);
        venta.setFecha(new Date(new java.util.Date().getTime())); // Usar java.sql.Date

        ventaDao.RegistrarVenta(venta);
        int idVenta = ventaDao.IdVenta();
        assertTrue("ERROR: No se pudo registrar la venta o obtener su ID. idVenta=" + idVenta, idVenta > 0);
        System.out.println("Venta registrada con ID: " + idVenta);

        // 4. Registrar el Detalle de la Venta
        System.out.println("\nPASO 4: Registrando el detalle de la venta...");
        Detalle detalle = new Detalle();
        detalle.setId_pro(producto.getId());
        detalle.setCantidad(cantidadComprada);
        detalle.setPrecio(producto.getPrecio());
        detalle.setId(idVenta); // ID de la venta a la que pertenece

        ventaDao.RegistrarDetalle(detalle);
        System.out.println("Detalle de venta registrado para producto ID: " + producto.getId());

        // 5. Actualizar Stock
        System.out.println("\nPASO 5: Actualizando stock del producto...");
        int nuevoStock = stockInicial - cantidadComprada;
        boolean stockActualizado = ventaDao.ActualizarStock(nuevoStock, producto.getId());
        assertTrue("ERROR: No se pudo actualizar el stock.", stockActualizado);
        System.out.println("Stock actualizado para producto ID: " + producto.getId());

        // 6. Verificación de Stock
        System.out.println("\nPASO 6: Verificando resultados de stock...");
        Productos productoActualizado = productosDao.buscarPorNombreExacto(nombreProducto);
        assertNotNull("ERROR: No se pudo re-buscar el producto después de la venta.", productoActualizado);
        int stockFinal = productoActualizado.getStock();
        int stockEsperado = stockInicial - cantidadComprada;

        System.out.println("Stock Inicial: " + stockInicial);
        System.out.println("Stock Final Real: " + stockFinal);
        System.out.println("Stock Final Esperado: " + stockEsperado);
        assertEquals("FALLO EN LA PRUEBA: El stock final no coincide con el esperado.", stockEsperado, stockFinal);
        
        // 7. Verificación de Datos de la Venta
        System.out.println("\nPASO 7: Verificando datos de la venta registrada...");
        Venta ventaRegistrada = ventaDao.BuscarVenta(idVenta);
        assertNotNull("Error: No se pudo encontrar la venta registrada en la BD.", ventaRegistrada);
        assertEquals("Error: El ID del cliente en la venta no es el correcto.", cliente.getId(), ventaRegistrada.getCliente());
        System.out.println("El ID del cliente en la venta es correcto: " + ventaRegistrada.getCliente());


        System.out.println("\n--- PRUEBA COMPLETADA CON ÉXITO (JUnit) ---");
    }
}