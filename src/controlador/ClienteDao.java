package controlador;
import modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author USUARIO
 */
public class ClienteDao {
    
    Conexion cn = new Conexion();
    
    public boolean RegistrarCliente(Cliente cl){
        String sql = "INSERT INTO clientes (dni, nombre, telefono, direccion) VALUES (?,?,?,?)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cl.getDni());
            ps.setString(2, cl.getNombre());
            ps.setString(3, cl.getTelefono());
            ps.setString(4, cl.getDireccion());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al registrar cliente: " + e.toString());
            return false;
        }
    }
    
    public List<Cliente> ListarCliente() {
        List<Cliente> ListaCl = new ArrayList<>();
        String sql = "SELECT * FROM clientes";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {               
                Cliente cl = new Cliente();
                cl.setId(rs.getInt("id"));
                cl.setDni(rs.getString("dni"));
                cl.setNombre(rs.getString("nombre"));
                cl.setTelefono(rs.getString("telefono"));
                cl.setDireccion(rs.getString("direccion"));
                ListaCl.add(cl);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar clientes: " + e.toString());
        }
        return ListaCl;
    }

   
    public boolean EliminarCliente(int id){
       String sql = "DELETE FROM clientes WHERE id = ?";
       try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
           ps.setInt(1, id);
           ps.execute();
           return true;
       } catch (SQLException e) {
           System.out.println("Error al eliminar cliente: " + e.toString());
           return false;
       }
   }
   
   public boolean ModificarCliente(Cliente cl){
       String sql = "UPDATE clientes SET dni=?, nombre=?, telefono=?, direccion=? WHERE id=?";
       try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
           ps.setString(1, cl.getDni());
           ps.setString(2, cl.getNombre());
           ps.setString(3, cl.getTelefono());
           ps.setString(4, cl.getDireccion());
           ps.setInt(5, cl.getId());
           ps.execute();
           return true;
       } catch (SQLException e) {
           System.out.println("Error al modificar cliente: " + e.toString());
           return false;
       }
   }
   
   public Cliente Buscarcliente(int dni){
       Cliente cl = new Cliente();
       String sql = "SELECT * FROM clientes WHERE dni = ?";
       try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
           ps.setInt(1, dni);
           try (ResultSet rs = ps.executeQuery()) {
               if (rs.next()) {
                   cl.setId(rs.getInt("id"));
                   cl.setNombre(rs.getString("nombre"));
                   cl.setTelefono(rs.getString("telefono"));
                   cl.setDireccion(rs.getString("direccion"));
               }
           }
       } catch (SQLException e) {
           System.out.println("Error al buscar cliente por DNI: " + e.toString());
       }
       return cl;
   }
   
   public List<Cliente> BuscarClientesPorNombre(String filtro) {
    List<Cliente> lista = new ArrayList<>();
    String sql = "SELECT * FROM clientes WHERE nombre LIKE ? LIMIT 10";
    try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, "%" + filtro + "%");
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cl = new Cliente();
                cl.setId(rs.getInt("id"));
                cl.setNombre(rs.getString("nombre"));
                cl.setDni(rs.getString("dni"));
                cl.setTelefono(rs.getString("telefono"));
                cl.setDireccion(rs.getString("direccion"));
                lista.add(cl);
            }
        }
    } catch (SQLException e) {
        System.out.println("Error al buscar clientes por nombre: " + e.toString());
    }
    return lista;
}
   
}