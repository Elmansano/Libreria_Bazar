package controlador;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    Connection con;

    public Connection getConnection() {
        try {
            String myBD = "jdbc:mysql://localhost:3306/libremarket?serverTimezone=UTC";
            Class.forName("com.mysql.cj.jdbc.Driver"); // Explicitly load the driver
            con = DriverManager.getConnection(myBD, "root", "root");
            return con;
        } catch (SQLException e) {
            System.out.println(e.toString());
        } catch (ClassNotFoundException e) {
            System.out.println("Driver not found: " + e.toString());
        }
        return null;
    }

}
