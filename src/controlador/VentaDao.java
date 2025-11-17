package controlador;

import modelo.Venta;
import modelo.Detalle;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VentaDao {
    Conexion cn = new Conexion();

    public int IdVenta(){
        int id = 0;
        String sql = "SELECT MAX(id) FROM ventas";
        try (Connection con = cn.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                id = rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener ID de venta: " + e.toString());
        }
        return id;
    }
    
    public boolean RegistrarVenta(Venta v){
        String sql = "INSERT INTO ventas (cliente, vendedor, total, fecha) VALUES (?,?,?,?)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            System.out.println("DEBUG DAO: Registrando venta para cliente ID: " + v.getCliente());
            ps.setInt(1, v.getCliente());
            ps.setString(2, v.getVendedor());
            ps.setDouble(3, v.getTotal());
            ps.setDate(4, v.getFecha());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al registrar venta: " + e.toString());
            return false;
        }
    }
    
    public boolean RegistrarDetalle(Detalle Dv){
       String sql = "INSERT INTO detalle (id_pro, cantidad, precio, id_venta) VALUES (?,?,?,?)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Dv.getId_pro());
            ps.setInt(2, Dv.getCantidad());
            ps.setDouble(3, Dv.getPrecio());
            ps.setInt(4, Dv.getId());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al registrar detalle de venta: " + e.toString());
            return false;
        }
    }
    
    public boolean ActualizarStock(int cant, int id){
        String sql = "UPDATE productos SET stock = ? WHERE id = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,cant);
            ps.setInt(2, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al actualizar stock: " + e.toString());
            return false;
        }
    }
    
    public List<Venta> Listarventas(){
       List<Venta> ListaVenta = new ArrayList<>();
       String sql = "SELECT c.id AS id_cli, c.nombre, v.* FROM clientes c INNER JOIN ventas v ON c.id = v.cliente";
       try (Connection con = cn.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
           
           while (rs.next()) {               
               Venta vent = new Venta();
               vent.setId(rs.getInt("id"));
               vent.setNombre_cli(rs.getString("nombre"));
               vent.setVendedor(rs.getString("vendedor"));
               vent.setTotal(rs.getDouble("total"));
               vent.setFecha(rs.getDate("fecha"));
               ListaVenta.add(vent);
           }
       } catch (SQLException e) {
           System.out.println("Error al listar ventas: " + e.toString());
       }
       return ListaVenta;
   }
    public Venta BuscarVenta(int id){
        Venta cl = new Venta();
        String sql = "SELECT * FROM ventas WHERE id = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cl.setId(rs.getInt("id"));
                    cl.setCliente(rs.getInt("cliente"));
                    cl.setTotal(rs.getDouble("total"));
                    cl.setVendedor(rs.getString("vendedor"));
                    cl.setFecha(rs.getDate("fecha"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar venta: " + e.toString());
        }
        return cl;
    }
    
    public List<Detalle> listarDetallesPorVenta(int idVenta) {
    List<Detalle> lista = new ArrayList<>();
    String sql = "SELECT d.*, p.nombre AS nombre_pro " +
                 "FROM detalle d " +
                 "INNER JOIN productos p ON d.id_pro = p.id " +
                 "WHERE d.id_venta = ?";
    try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, idVenta);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Detalle det = new Detalle();
                det.setId(rs.getInt("id"));
                det.setId_pro(rs.getInt("id_pro"));
                det.setCantidad(rs.getInt("cantidad"));
                det.setPrecio(rs.getDouble("precio"));
                det.setId_venta(rs.getInt("id_venta"));
                det.setNombreProducto(rs.getString("nombre_pro"));
                lista.add(det);
            }
        }
    } catch (SQLException e) {
        System.out.println("Error al listar detalles por venta: " + e.toString());
    }
    return lista;
}


}