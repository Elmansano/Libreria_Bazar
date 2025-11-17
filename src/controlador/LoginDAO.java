package controlador;
import modelo.login;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LoginDAO {
    Conexion cn = new Conexion();
    
    public login log(String correo, String pass){
        login l = new login();
        String sql = "SELECT * FROM usuarios WHERE correo = ? AND pass = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, correo);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()) {
                    l.setId(rs.getInt("id"));
                    l.setNombre(rs.getString("nombre"));
                    l.setCorreo(rs.getString("correo"));
                    l.setPass(rs.getString("pass"));
                    l.setRol(rs.getString("rol"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error en login: " + e.toString());
        }
        return l;
    }
    
    public boolean Registrar(login reg){
        String sql = "INSERT INTO usuarios (nombre, correo, pass, rol) VALUES (?,?,?,?)";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, reg.getNombre());
            ps.setString(2, reg.getCorreo());
            ps.setString(3, reg.getPass());
            ps.setString(4, reg.getRol());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al registrar usuario: " + e.toString());
            return false;
        }
    }
    
    public List<login> ListarUsuarios(){
       List<login> Lista = new ArrayList<>();
       String sql = "SELECT * FROM usuarios";
       try (Connection con = cn.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
           
           while (rs.next()) {               
               login lg = new login();
               lg.setId(rs.getInt("id"));
               lg.setNombre(rs.getString("nombre"));
               lg.setCorreo(rs.getString("correo"));
               lg.setRol(rs.getString("rol"));
               lg.setPass(rs.getString("pass")); 
               Lista.add(lg);
           }
       } catch (SQLException e) {
           System.out.println("Error al listar usuarios: " + e.toString());
       }
       return Lista;
   }
    
    public boolean eliminarUsuario(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)){
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar usuario: " + e.toString());
            return false;
        }
    }
    
    private String obtenerPassActual(int id) {
        String sql = "SELECT pass FROM usuarios WHERE id=?";
        try (Connection con = cn.getConnection(); PreparedStatement ps = con.prepareStatement(sql)){
            ps.setInt(1, id);
            try(ResultSet rs = ps.executeQuery()){
                if (rs.next()) {
                    return rs.getString("pass");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener pass actual: " + e.toString());
        }
        return ""; // si no encuentra nada, devolvemos vacío
    }

    public boolean EditarUsuario(login l) {
        String sql = "UPDATE usuarios SET nombre=?, correo=?, pass=?, rol=? WHERE id=?";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, l.getNombre());
            ps.setString(2, l.getCorreo());

            if (l.getPass() == null || l.getPass().trim().isEmpty()) {
                ps.setString(3, obtenerPassActual(l.getId()));
            } else {
                ps.setString(3, l.getPass());
            }

            ps.setString(4, l.getRol());
            ps.setInt(5, l.getId());

            int filas = ps.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            System.out.println("Error al editar usuario: " + e.getMessage());
            return false;
   }
 }

}