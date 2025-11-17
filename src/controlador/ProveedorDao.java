package controlador;
import modelo.Proveedor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDao {
    Conexion cn = new Conexion();

    public boolean RegistrarProveedor(Proveedor pr){
        String sql = "INSERT INTO proveedor(ruc, nombre, telefono, direccion) VALUES (?,?,?,?)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
           ps.setString(1, pr.getRuc());
           ps.setString(2, pr.getNombre());
           ps.setString(3, pr.getTelefono());
           ps.setString(4, pr.getDireccion());
           ps.execute();
           return true;
        } catch (SQLException e) {
            System.out.println("Error al registrar proveedor: " + e.toString());
            return false;
        }
    }
    
    public List<Proveedor> ListarProveedor(){
        List<Proveedor> Listapr = new ArrayList<>();
        String sql = "SELECT * FROM proveedor";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {                
                Proveedor pr = new Proveedor();
                pr.setId(rs.getInt("id"));
                pr.setRuc(rs.getString("ruc"));
                pr.setNombre(rs.getString("nombre"));
                pr.setTelefono(rs.getString("telefono"));
                pr.setDireccion(rs.getString("direccion"));
                Listapr.add(pr);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar proveedores: " + e.toString());
        }
        return Listapr;
    }
    
    public boolean EliminarProveedor(int id){
        String sql = "DELETE FROM proveedor WHERE id = ? ";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar proveedor: " + e.toString());
            return false;
        }
    }
    
    public boolean ModificarProveedor(Proveedor pr){
        String sql = "UPDATE proveedor SET ruc=?, nombre=?, telefono=?, direccion=? WHERE id=?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pr.getRuc());
            ps.setString(2, pr.getNombre());
            ps.setString(3, pr.getTelefono());
            ps.setString(4, pr.getDireccion());
            ps.setInt(5, pr.getId());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al modificar proveedor: " + e.toString());
            return false;
        }
    }
    
    public Proveedor BuscarProveedor(String ruc){
        Proveedor pr = null;
        String sql = "SELECT * FROM proveedor WHERE ruc = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ruc);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    pr = new Proveedor();
                    pr.setId(rs.getInt("id"));
                    pr.setRuc(rs.getString("ruc"));
                    pr.setNombre(rs.getString("nombre"));
                    pr.setTelefono(rs.getString("telefono"));
                    pr.setDireccion(rs.getString("direccion"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar proveedor: " + e.toString());
        }
        return pr;
    }
    
    public List<Proveedor> BuscarProveedoresPorNombre(String filtro) {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT * FROM proveedor WHERE nombre LIKE ? LIMIT 10";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + filtro + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Proveedor pr = new Proveedor();
                    pr.setId(rs.getInt("id"));
                    pr.setRuc(rs.getString("ruc"));
                    pr.setNombre(rs.getString("nombre"));
                    pr.setTelefono(rs.getString("telefono"));
                    pr.setDireccion(rs.getString("direccion"));
                    lista.add(pr);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar proveedores por nombre: " + e.toString());
        }
        return lista;
    }
}