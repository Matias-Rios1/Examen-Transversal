package cl.duoc.eft.verdeurbano.conexion;

import java.sql.*;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/verde_urbano";
    private static final String USUARIO = "alumno_java";
    private static final String CLAVE = "duoc2026";

    public static Connection conexion() throws SQLException{
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
